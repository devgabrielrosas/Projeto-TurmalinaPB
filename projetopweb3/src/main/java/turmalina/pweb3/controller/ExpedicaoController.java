package turmalina.pweb3.controller;

import java.net.URI;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;

import turmalina.pweb3.dto.ExpedicaoFiltro;
import turmalina.pweb3.dto.ExpedicaoRequest;
import turmalina.pweb3.dto.ExpedicaoResponse;
import turmalina.pweb3.dto.ExpedicaoResumoResponse;
import turmalina.pweb3.service.ExpedicaoService;

@RestController
@RequestMapping("/api/expedicoes")
public class ExpedicaoController {

    private final ExpedicaoService service;

    public ExpedicaoController(ExpedicaoService service) {
        this.service = service;
    }
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @PostMapping
    public ResponseEntity<ExpedicaoResponse> criar(
            @Valid @RequestBody ExpedicaoRequest request) {

        ExpedicaoResponse expedicao = service.criar(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(expedicao.id())
                .toUri();

        return ResponseEntity.created(location).body(expedicao);
    }

    @GetMapping
    public PagedModel<ExpedicaoResumoResponse> listar(
            @Valid @ModelAttribute ExpedicaoFiltro filtro,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        return new PagedModel<>(service.buscarComFiltros(filtro, pageable));
    }

    @GetMapping("/{id}")
    public ExpedicaoResponse buscarPorId(@PathVariable Long id) {

        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ExpedicaoResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ExpedicaoRequest request) {

        return service.atualizar(id, request);
    }
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        service.excluir(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping(
        value = "/{id}/mapa",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Void> enviarMapa(
            @PathVariable Long id,
            @RequestParam("arquivo") MultipartFile arquivo) {

        service.enviarMapa(id, arquivo);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/mapa")
    public ResponseEntity<byte[]> baixarMapa(@PathVariable Long id) {

        byte[] mapa = service.baixarMapa(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"mapa-" + id + ".bin\""
                )
                .body(mapa);
    }

}