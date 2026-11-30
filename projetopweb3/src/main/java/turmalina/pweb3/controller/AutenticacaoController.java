package turmalina.pweb3.controller;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import turmalina.pweb3.dto.LoginRequest;
import turmalina.pweb3.dto.LoginResponse;
import turmalina.pweb3.service.AutenticacaoService;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Emissão de tokens Bearer JWT.")
public class AutenticacaoController {

    private final AutenticacaoService service;

    public AutenticacaoController(AutenticacaoService service) {
        this.service = service;
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuário", description = "Emite o token que deve ser informado em Authorize "
            + "para usar as operações protegidas.")
    @ApiResponse(responseCode = "200", description = "Token emitido.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", ref = "#/components/responses/DadosInvalidos")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        return service.autenticar(request);
    }
}
