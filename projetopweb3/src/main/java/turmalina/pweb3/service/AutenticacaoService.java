package turmalina.pweb3.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import turmalina.pweb3.dto.LoginRequest;
import turmalina.pweb3.dto.LoginResponse;
import turmalina.pweb3.security.JwtService;

@Service
public class AutenticacaoService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AutenticacaoService(
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponse autenticar(LoginRequest request) {

        var authenticationToken =
                new UsernamePasswordAuthenticationToken(
                    request.login(),
                    request.senha()
                );

        var authentication =
                authenticationManager.authenticate(authenticationToken);

        String token = jwtService.gerarToken(authentication);

        return new LoginResponse(
            token,
            "Bearer",
            jwtService.getExpiration()
        );
    }
}