package turmalina.pweb3.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import turmalina.pweb3.dto.ExpedicaoFiltro;
import turmalina.pweb3.dto.ExpedicaoResumoResponse;
import turmalina.pweb3.exception.ParametroInvalidoException;
import turmalina.pweb3.model.entity.Caverna;
import turmalina.pweb3.model.entity.Expedicao;
import turmalina.pweb3.model.entity.Setor;

@Repository
public class ExpedicaoRepositoryImpl implements ExpedicaoRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<ExpedicaoResumoResponse> buscarComFiltros(ExpedicaoFiltro filtro, Pageable pageable) {
        CriteriaBuilder builder = em.getCriteriaBuilder();
        var criteria = builder.createQuery(ExpedicaoResumoResponse.class);
        Root<Expedicao> expedicao = criteria.from(Expedicao.class);
        Join<Expedicao, Caverna> caverna = expedicao.join("caverna");

        criteria.select(builder.construct(ExpedicaoResumoResponse.class,
                expedicao.get("id"),
                expedicao.get("codigo"),
                expedicao.get("titulo"),
                caverna.get("id"),
                caverna.get("nome"),
                expedicao.get("inicioPrevisto"),
                expedicao.get("terminoPrevisto"),
                expedicao.get("orcamentoAprovado"),
                expedicao.get("situacao")));
        criteria.where(criarPredicados(filtro, builder, expedicao, caverna));
        criteria.distinct(true);
        criteria.orderBy(criarOrdenacao(pageable.getSort(), builder, expedicao, caverna));

        var query = em.createQuery(criteria);
        if (pageable.isPaged()) {
            if (pageable.getOffset() > Integer.MAX_VALUE) {
                throw new ParametroInvalidoException("page", "A página solicitada excede o limite de consulta.");
            }
            query.setFirstResult((int) pageable.getOffset());
            query.setMaxResults(pageable.getPageSize());
        }

        List<ExpedicaoResumoResponse> resultados = query.getResultList();
        return new PageImpl<>(resultados, pageable, contar(filtro, builder));
    }

    private long contar(ExpedicaoFiltro filtro, CriteriaBuilder builder) {
        var criteria = builder.createQuery(Long.class);
        Root<Expedicao> expedicao = criteria.from(Expedicao.class);
        Join<Expedicao, Caverna> caverna = expedicao.join("caverna");

        criteria.select(builder.countDistinct(expedicao.get("id")));
        criteria.where(criarPredicados(filtro, builder, expedicao, caverna));

        return em.createQuery(criteria).getSingleResult();
    }

    private Predicate[] criarPredicados(ExpedicaoFiltro filtro, CriteriaBuilder builder,
            Root<Expedicao> expedicao, Join<Expedicao, Caverna> caverna) {
        List<Predicate> predicados = new ArrayList<>();

        if (filtro.situacao() != null) {
            predicados.add(builder.equal(expedicao.get("situacao"), filtro.situacao()));
        }
        if (filtro.inicioDe() != null) {
            predicados.add(builder.greaterThanOrEqualTo(
                    expedicao.<LocalDateTime>get("inicioPrevisto"), filtro.inicioDe()));
        }
        if (filtro.inicioAte() != null) {
            predicados.add(builder.lessThanOrEqualTo(
                    expedicao.<LocalDateTime>get("inicioPrevisto"), filtro.inicioAte()));
        }
        if (filtro.cavernaId() != null) {
            predicados.add(builder.equal(caverna.get("id"), filtro.cavernaId()));
        }
        if (filtro.orcamentoMinimo() != null) {
            predicados.add(builder.greaterThanOrEqualTo(
                    expedicao.<BigDecimal>get("orcamentoAprovado"), filtro.orcamentoMinimo()));
        }
        if (filtro.dificuldadeSetor() != null) {
            Join<Expedicao, Setor> setor = expedicao.join("setores");
            predicados.add(builder.equal(setor.get("nivelDificuldade"), filtro.dificuldadeSetor()));
        }

        return predicados.toArray(Predicate[]::new);
    }

    private List<Order> criarOrdenacao(Sort sort, CriteriaBuilder builder,
            Root<Expedicao> expedicao, Join<Expedicao, Caverna> caverna) {

        Map<String, Expression<?>> campos = Map.of(
                "id", expedicao.get("id"),
                "codigo", expedicao.get("codigo"),
                "titulo", expedicao.get("titulo"),
                "inicioPrevisto", expedicao.get("inicioPrevisto"),
                "terminoPrevisto", expedicao.get("terminoPrevisto"),
                "orcamentoAprovado", expedicao.get("orcamentoAprovado"),
                "situacao", expedicao.get("situacao"),
                "caverna.id", caverna.get("id"),
                "caverna.nome", caverna.get("nome"));
        List<Order> ordens = new ArrayList<>();

        for (Sort.Order ordem : sort) {
            Expression<?> campo = campos.get(ordem.getProperty());
            if (campo == null) {
                throw new ParametroInvalidoException("sort", "Use um campo da listagem de expedições para ordenar.");
            }
            if (ordem.isIgnoreCase() || ordem.getNullHandling() != Sort.NullHandling.NATIVE) {
                throw new ParametroInvalidoException("sort", "Use apenas a direção asc ou desc na ordenação.");
            }
            ordens.add(ordem.isAscending() ? builder.asc(campo) : builder.desc(campo));
        }

        if (sort.getOrderFor("id") == null) {
            ordens.add(builder.asc(expedicao.get("id")));
        }
        return ordens;
    }
}
