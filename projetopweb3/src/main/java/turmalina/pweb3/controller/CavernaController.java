package turmalina.pweb3.controller;

import java.net.URI;
import java.util.Set;

import org.springdoc.core.annotations.ParameterObject;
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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import turmalina.pweb3.dto.CavernaRequest;
import turmalina.pweb3.dto.CavernaResponse;
import turmalina.pweb3.exception.ParametroInvalidoException;
import turmalina.pweb3.service.CavernaService;

@RestController
@RequestMapping("/api/cavernas")
@Tag(name = "Cavernas", description = "Cadastro de cavernas e suas localizações.")
@SecurityRequirement(name = "bearerAuth")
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
    @Operation(summary = "Cadastrar caverna", description = "Requer perfil PESQUISADOR ou ADMINISTRADOR.")
    @ApiResponse(responseCode = "201", description = "Caverna cadastrada.", useReturnTypeSchema = true,
            headers = @Header(name = "Location", description = "URL da caverna criada.",
                    schema = @Schema(type = "string", format = "uri")))
    @ApiResponse(responseCode = "400", ref = "#/components/responses/DadosInvalidos")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/AcessoNegado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<CavernaResponse> criar(@Valid @RequestBody CavernaRequest request) {
        CavernaResponse caverna = service.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(caverna.id())
                .toUri();

        return ResponseEntity.created(location).body(caverna);
    }

    @GetMapping
    @Operation(summary = "Listar cavernas", description = "A página começa em 0. Por padrão, retorna até 20 registros "
            + "ordenados por ID crescente. Para ordenar pelo nome, use nome,asc.")
    @ApiResponse(responseCode = "200", description = "Página de cavernas.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", ref = "#/components/responses/DadosInvalidos")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    public PagedModel<CavernaResponse> listar(@ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        for (var ordem : pageable.getSort()) {
            if (!CAMPOS_ORDENAVEIS.contains(ordem.getProperty())) {
                throw new ParametroInvalidoException("sort", "Use um campo cadastral de caverna para ordenar.");
            }
        }

        return new PagedModel<>(service.listar(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar caverna por ID")
    @ApiResponse(responseCode = "200", description = "Cadastro da caverna.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", ref = "#/components/responses/DadosInvalidos")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    public CavernaResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar caverna", description = "Substitui os dados cadastrais e preserva os setores. "
            + "Requer perfil PESQUISADOR ou ADMINISTRADOR.")
    @ApiResponse(responseCode = "200", description = "Cadastro atualizado.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", ref = "#/components/responses/DadosInvalidos")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/AcessoNegado")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public CavernaResponse atualizar(@PathVariable Long id, @Valid @RequestBody CavernaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir caverna", description = "Requer perfil PESQUISADOR ou ADMINISTRADOR. "
            + "Um vínculo com outro registro pode impedir a exclusão.")
    @ApiResponse(responseCode = "204", description = "Caverna excluída.", content = @Content)
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/AcessoNegado")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
