package turmalina.pweb3.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import turmalina.pweb3.dto.CavernaRequest;
import turmalina.pweb3.dto.CavernaResponse;
import turmalina.pweb3.exception.CavernaNaoEncontradaException;
import turmalina.pweb3.exception.CodigoAmbientalEmUsoException;
import turmalina.pweb3.mapper.CavernaMapper;
import turmalina.pweb3.model.entity.Caverna;
import turmalina.pweb3.repository.CavernaRepository;

@Service
public class CavernaService {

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

        Caverna caverna = mapper.paraEntidade(request);
        return mapper.paraResposta(repository.saveAndFlush(caverna));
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
        return mapper.paraResposta(repository.saveAndFlush(caverna));
    }

    @Transactional
    public void excluir(Long id) {
        Caverna caverna = buscarCaverna(id);

        repository.delete(caverna);
        repository.flush();
    }

    private Caverna buscarCaverna(Long id) {
        return repository.findById(id).orElseThrow(() -> new CavernaNaoEncontradaException(id));
    }
}
