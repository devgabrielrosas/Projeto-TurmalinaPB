package turmalina.pweb3.controller;

import java.net.URI;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;
import turmalina.pweb3.dto.CavernaRequest;
import turmalina.pweb3.dto.CavernaResponse;
import turmalina.pweb3.exception.ParametroInvalidoException;
import turmalina.pweb3.service.CavernaService;

@RestController
@RequestMapping("/api/cavernas")
public class CavernaController {

    private static final Set<String> CAMPOS_ORDENAVEIS = Set.of(
            "id", "nome", "codigoAmbiental", "municipio", "uf", "altitude", "extensaoConhecida",
            "dataUltimaInspecao", "acessoPermitido", "localizacao.longitude", "localizacao.latitude",
            "localizacao.datum");

    private final CavernaService service;

    public CavernaController(CavernaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CavernaResponse> criar(@Valid @RequestBody CavernaRequest request) {
        CavernaResponse caverna = service.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(caverna.id())
                .toUri();

        return ResponseEntity.created(location).body(caverna);
    }

    @GetMapping
    public PagedModel<CavernaResponse> listar(@PageableDefault(size = 20, sort = "id") Pageable pageable) {
        for (var ordem : pageable.getSort()) {
            if (!CAMPOS_ORDENAVEIS.contains(ordem.getProperty())) {
                throw new ParametroInvalidoException("sort", "Use um campo cadastral de caverna para ordenar.");
            }
        }

        return new PagedModel<>(service.listar(pageable));
    }

    @GetMapping("/{id}")
    public CavernaResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public CavernaResponse atualizar(@PathVariable Long id, @Valid @RequestBody CavernaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
