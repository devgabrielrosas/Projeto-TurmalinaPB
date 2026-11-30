package turmalina.pweb3.service;

import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;
import turmalina.pweb3.exception.MapaNaoEncontradoException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import turmalina.pweb3.dto.ExpedicaoFiltro;
import turmalina.pweb3.dto.ExpedicaoRequest;
import turmalina.pweb3.dto.ExpedicaoResponse;
import turmalina.pweb3.dto.ExpedicaoResumoResponse;

import turmalina.pweb3.exception.CavernaNaoEncontradaException;
import turmalina.pweb3.exception.CodigoExpedicaoEmUsoException;
import turmalina.pweb3.exception.ExpedicaoNaoEncontradaException;
import turmalina.pweb3.exception.ParametroInvalidoException;

import turmalina.pweb3.mapper.ExpedicaoMapper;
import turmalina.pweb3.mapper.PlanoSegurancaMapper;

import turmalina.pweb3.model.entity.Caverna;
import turmalina.pweb3.model.entity.Expedicao;
import turmalina.pweb3.model.entity.PlanoSeguranca;
import turmalina.pweb3.model.entity.Setor;

import turmalina.pweb3.repository.CavernaRepository;
import turmalina.pweb3.repository.ExpedicaoRepository;
import turmalina.pweb3.repository.SetorRepository;

@Service
public class ExpedicaoService {

    private final ExpedicaoRepository repository;
    private final CavernaRepository cavernaRepository;
    private final SetorRepository setorRepository;
    private final ExpedicaoMapper mapper;
    private final PlanoSegurancaMapper planoMapper;

    public ExpedicaoService(
            ExpedicaoRepository repository,
            CavernaRepository cavernaRepository,
            SetorRepository setorRepository,
            ExpedicaoMapper mapper,
            PlanoSegurancaMapper planoMapper) {

        this.repository = repository;
        this.cavernaRepository = cavernaRepository;
        this.setorRepository = setorRepository;
        this.mapper = mapper;
        this.planoMapper = planoMapper;
    }

    @Transactional
    public ExpedicaoResponse criar(ExpedicaoRequest request) {

        if (repository.existsByCodigo(request.codigo())) {
            throw new CodigoExpedicaoEmUsoException(request.codigo());
        }

        validarDatas(request);

        Caverna caverna = buscarCaverna(request.cavernaId());
        Set<Setor> setores = buscarSetores(request.setoresIds(), caverna);

        Expedicao expedicao = mapper.paraEntidade(request);

        expedicao.setCaverna(caverna);
        expedicao.getSetores().addAll(setores);

        PlanoSeguranca plano =
                planoMapper.paraEntidade(request.planoSeguranca());

        expedicao.setPlanoSeguranca(plano);
        plano.setExpedicao(expedicao);

        return salvar(expedicao);
    }

    @Transactional(readOnly = true)
    public Page<ExpedicaoResumoResponse> buscarComFiltros(
            ExpedicaoFiltro filtro, Pageable pageable) {

        if (filtro.inicioDe() != null && filtro.inicioAte() != null
                && filtro.inicioDe().isAfter(filtro.inicioAte())) {

            throw new ParametroInvalidoException(
                "inicioAte",
                "Deve ser igual ou posterior a inicioDe."
            );
        }

        return repository.buscarComFiltros(filtro, pageable);
    }

    @Transactional(readOnly = true)
    public ExpedicaoResponse buscarPorId(Long id) {

        return mapper.paraResposta(buscarExpedicao(id));
    }

    @Transactional
    public ExpedicaoResponse atualizar(Long id, ExpedicaoRequest request) {

        Expedicao expedicao = buscarExpedicao(id);

        if (repository.existsByCodigoAndIdNot(request.codigo(), id)) {
            throw new CodigoExpedicaoEmUsoException(request.codigo());
        }

        validarDatas(request);

        Caverna caverna = buscarCaverna(request.cavernaId());
        Set<Setor> setores = buscarSetores(request.setoresIds(), caverna);

        mapper.atualizar(request, expedicao);

        expedicao.setCaverna(caverna);

        expedicao.getSetores().clear();
        expedicao.getSetores().addAll(setores);

        planoMapper.atualizar(
            request.planoSeguranca(),
            expedicao.getPlanoSeguranca()
        );

        return salvar(expedicao);
    }

    @Transactional
    public void excluir(Long id) {

        Expedicao expedicao = buscarExpedicao(id);

        repository.delete(expedicao);
        repository.flush();
    }

    private Expedicao buscarExpedicao(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ExpedicaoNaoEncontradaException(id));
    }

    private Caverna buscarCaverna(Long id) {

        return cavernaRepository.findById(id)
                .orElseThrow(() -> new CavernaNaoEncontradaException(id));
    }

    private Set<Setor> buscarSetores(Set<Long> ids, Caverna caverna) {

        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }

        List<Setor> setores = setorRepository.findAllById(ids);

        if (setores.size() != ids.size()) {
            throw new ParametroInvalidoException(
                "setoresIds",
                "Um ou mais setores informados não existem."
            );
        }

        for (Setor setor : setores) {

            if (!setor.getCaverna().getId().equals(caverna.getId())) {

                throw new ParametroInvalidoException(
                    "setoresIds",
                    "Todos os setores devem pertencer à caverna informada."
                );
            }
        }

        return new HashSet<>(setores);
    }

    private void validarDatas(ExpedicaoRequest request) {

        if (!request.terminoPrevisto().isAfter(request.inicioPrevisto())) {

            throw new ParametroInvalidoException(
                "terminoPrevisto",
                "O término previsto deve ser posterior ao início previsto."
            );
        }
    }

    private ExpedicaoResponse salvar(Expedicao expedicao) {

        return mapper.paraResposta(repository.saveAndFlush(expedicao));
    }

    @Transactional
    public void enviarMapa(Long id, MultipartFile arquivo) {

        Expedicao expedicao = buscarExpedicao(id);

        if (arquivo.isEmpty()) {
            throw new ParametroInvalidoException(
                "arquivo",
                "O arquivo não pode estar vazio."
            );
        }

        try {
            expedicao.getPlanoSeguranca().setMapaRota(arquivo.getBytes());

            repository.saveAndFlush(expedicao);

        } catch (IOException e) {
            throw new IllegalStateException(
                "Não foi possível ler o arquivo.", e
            );
        }
    }

    @Transactional(readOnly = true)
    public byte[] baixarMapa(Long id) {

        Expedicao expedicao = buscarExpedicao(id);

        byte[] mapa = expedicao.getPlanoSeguranca().getMapaRota();

        if (mapa == null || mapa.length == 0) {
            throw new MapaNaoEncontradoException(id);
        }

        return mapa;
    }

}