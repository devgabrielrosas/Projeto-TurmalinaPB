package turmalina.pweb3.controller;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import turmalina.pweb3.dto.ExpedicaoFiltro;
import turmalina.pweb3.dto.ExpedicaoRequest;
import turmalina.pweb3.dto.ExpedicaoResponse;
import turmalina.pweb3.dto.ExpedicaoResumoResponse;
import turmalina.pweb3.service.ExpedicaoService;

@RestController
@RequestMapping("/api/expedicoes")
@Tag(name = "Expedições", description = "Cadastro, busca por filtros e mapas de segurança de expedições.")
@SecurityRequirement(name = "bearerAuth")
public class ExpedicaoController {

    private final ExpedicaoService service;

    public ExpedicaoController(ExpedicaoService service) {
        this.service = service;
    }

    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @PostMapping
    @Operation(summary = "Cadastrar expedição", description = "Cria também o plano de segurança. "
            + "Requer perfil PESQUISADOR ou ADMINISTRADOR.")
    @ApiResponse(responseCode = "201", description = "Expedição cadastrada.", useReturnTypeSchema = true,
            headers = @Header(name = "Location", description = "URL da expedição criada.",
                    schema = @Schema(type = "string", format = "uri")))
    @ApiResponse(responseCode = "400", ref = "#/components/responses/DadosInvalidos")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/AcessoNegado")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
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
    @Operation(summary = "Listar expedições com filtros", description = "Os filtros informados são combinados. "
            + "A página começa em 0 e a ordenação padrão é id,asc.")
    @ApiResponse(responseCode = "200", description = "Página de resumos de expedições.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", ref = "#/components/responses/DadosInvalidos")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    public PagedModel<ExpedicaoResumoResponse> listar(
            @ParameterObject @Valid @ModelAttribute ExpedicaoFiltro filtro,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        return new PagedModel<>(service.buscarComFiltros(filtro, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar expedição por ID", description = "Retorna os dados do plano de segurança. "
            + "O mapa binário tem um endpoint de download próprio.")
    @ApiResponse(responseCode = "200", description = "Cadastro da expedição.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", ref = "#/components/responses/DadosInvalidos")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    public ExpedicaoResponse buscarPorId(@PathVariable Long id) {

        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar expedição", description = "Substitui os dados cadastrais e preserva o mapa de rota. "
            + "Requer perfil PESQUISADOR ou ADMINISTRADOR.")
    @ApiResponse(responseCode = "200", description = "Expedição atualizada.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", ref = "#/components/responses/DadosInvalidos")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/AcessoNegado")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ExpedicaoResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ExpedicaoRequest request) {

        return service.atualizar(id, request);
    }

    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir expedição", description = "Requer perfil PESQUISADOR ou ADMINISTRADOR. "
            + "Um vínculo com outro registro pode impedir a exclusão.")
    @ApiResponse(responseCode = "204", description = "Expedição excluída.", content = @Content)
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/AcessoNegado")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        service.excluir(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping(
        value = "/{id}/mapa",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(summary = "Enviar mapa de segurança", description = "Grava ou substitui o mapa binário do plano. "
            + "Requer perfil PESQUISADOR ou ADMINISTRADOR.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                            schema = @Schema(type = "object", requiredProperties = "arquivo"),
                            schemaProperties = @SchemaProperty(name = "arquivo",
                                    schema = @Schema(type = "string", format = "binary",
                                            description = "Arquivo não vazio, com até 10 MB.")))))
    @ApiResponse(responseCode = "204", description = "Mapa gravado.", content = @Content)
    @ApiResponse(responseCode = "400", ref = "#/components/responses/DadosInvalidos")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/AcessoNegado")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
    @ApiResponse(responseCode = "413", ref = "#/components/responses/ArquivoGrande")
    public ResponseEntity<Void> enviarMapa(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestParam("arquivo") MultipartFile arquivo) {

        service.enviarMapa(id, arquivo);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/mapa")
    @Operation(summary = "Baixar mapa de segurança")
    @ApiResponse(responseCode = "200", description = "Arquivo binário do mapa.",
            headers = @Header(name = HttpHeaders.CONTENT_DISPOSITION, description = "Nome do arquivo para download.",
                    schema = @Schema(type = "string")),
            content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                    schema = @Schema(type = "string", format = "binary")))
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NaoEncontrado")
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
