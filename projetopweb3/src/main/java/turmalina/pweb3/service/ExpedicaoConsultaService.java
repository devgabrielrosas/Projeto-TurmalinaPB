package turmalina.pweb3.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import turmalina.pweb3.dto.ExpedicaoFiltro;
import turmalina.pweb3.dto.ExpedicaoResumoResponse;
import turmalina.pweb3.exception.ParametroInvalidoException;
import turmalina.pweb3.repository.ExpedicaoRepository;

@Service
public class ExpedicaoConsultaService {

    private final ExpedicaoRepository repository;

    public ExpedicaoConsultaService(ExpedicaoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<ExpedicaoResumoResponse> buscarComFiltros(ExpedicaoFiltro filtro, Pageable pageable) {
        if (filtro.inicioDe() != null && filtro.inicioAte() != null
                && filtro.inicioDe().isAfter(filtro.inicioAte())) {
            throw new ParametroInvalidoException("inicioAte", "Deve ser igual ou posterior a inicioDe.");
        }

        return repository.buscarComFiltros(filtro, pageable);
    }
}
