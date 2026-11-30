package turmalina.pweb3.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import turmalina.pweb3.dto.ExpedicaoFiltro;
import turmalina.pweb3.dto.ExpedicaoResumoResponse;

public interface ExpedicaoRepositoryCustom {

    Page<ExpedicaoResumoResponse> buscarComFiltros(ExpedicaoFiltro filtro, Pageable pageable);
}
