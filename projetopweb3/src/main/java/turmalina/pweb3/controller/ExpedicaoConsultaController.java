package turmalina.pweb3.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import turmalina.pweb3.dto.ExpedicaoFiltro;
import turmalina.pweb3.dto.ExpedicaoResumoResponse;
import turmalina.pweb3.service.ExpedicaoConsultaService;

@RestController
@RequestMapping("/api/expedicoes")
public class ExpedicaoConsultaController {

    private final ExpedicaoConsultaService service;

    public ExpedicaoConsultaController(ExpedicaoConsultaService service) {
        this.service = service;
    }

    @GetMapping
    public PagedModel<ExpedicaoResumoResponse> listar(@Valid @ModelAttribute ExpedicaoFiltro filtro,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return new PagedModel<>(service.buscarComFiltros(filtro, pageable));
    }
}
