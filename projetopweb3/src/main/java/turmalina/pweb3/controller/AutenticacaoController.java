package turmalina.pweb3.controller;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import turmalina.pweb3.dto.LoginRequest;
import turmalina.pweb3.dto.LoginResponse;
import turmalina.pweb3.service.AutenticacaoService;

@RestController
@RequestMapping("/api/auth")
public class AutenticacaoController {

    private final AutenticacaoService service;

    public AutenticacaoController(AutenticacaoService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        return service.autenticar(request);
    }
}