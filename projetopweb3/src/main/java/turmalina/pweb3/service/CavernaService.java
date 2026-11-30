package turmalina.pweb3.service;

import java.sql.SQLException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import turmalina.pweb3.dto.CavernaRequest;
import turmalina.pweb3.dto.CavernaResponse;
import turmalina.pweb3.exception.CavernaEmUsoException;
import turmalina.pweb3.exception.CavernaNaoEncontradaException;
import turmalina.pweb3.exception.CodigoAmbientalEmUsoException;
import turmalina.pweb3.mapper.CavernaMapper;
import turmalina.pweb3.model.entity.Caverna;
import turmalina.pweb3.repository.CavernaRepository;

@Service
public class CavernaService {

    private static final String VIOLACAO_CHAVE_ESTRANGEIRA = "23503";
    private static final String VIOLACAO_UNICIDADE = "23505";

    private final CavernaRepository repository;
    private final CavernaMapper mapper;

    public CavernaService(CavernaRepository repository, CavernaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public CavernaResponse criar(CavernaRequest request) {
        if (repository.existsByCodigoAmbiental(request.codigoAmbiental())) {
            throw new CodigoAmbientalEmUsoException(request.codigoAmbiental());
        }

        return salvar(mapper.paraEntidade(request));
    }

    @Transactional(readOnly = true)
    public CavernaResponse buscarPorId(Long id) {
        return mapper.paraResposta(buscarCaverna(id));
    }

    @Transactional(readOnly = true)
    public Page<CavernaResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::paraResposta);
    }

    @Transactional
    public CavernaResponse atualizar(Long id, CavernaRequest request) {
        Caverna caverna = buscarCaverna(id);
        if (repository.existsByCodigoAmbientalAndIdNot(request.codigoAmbiental(), id)) {
            throw new CodigoAmbientalEmUsoException(request.codigoAmbiental());
        }

        mapper.atualizar(request, caverna);
        return salvar(caverna);
    }

    @Transactional
    public void excluir(Long id) {
        Caverna caverna = buscarCaverna(id);

        try {
            repository.delete(caverna);
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            if (temSqlState(exception, VIOLACAO_CHAVE_ESTRANGEIRA)) {
                throw new CavernaEmUsoException(id, exception);
            }
            throw exception;
        }
    }

    private Caverna buscarCaverna(Long id) {
        return repository.findById(id).orElseThrow(() -> new CavernaNaoEncontradaException(id));
    }

    private CavernaResponse salvar(Caverna caverna) {
        try {
            return mapper.paraResposta(repository.saveAndFlush(caverna));
        } catch (DataIntegrityViolationException exception) {
            if (temSqlState(exception, VIOLACAO_UNICIDADE)) {
                throw new CodigoAmbientalEmUsoException(caverna.getCodigoAmbiental(), exception);
            }
            throw exception;
        }
    }

    private boolean temSqlState(DataIntegrityViolationException exception, String sqlState) {
        return exception.getMostSpecificCause() instanceof SQLException causa
                && sqlState.equals(causa.getSQLState());
    }
}
