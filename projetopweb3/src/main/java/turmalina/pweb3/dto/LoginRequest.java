package turmalina.pweb3.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais de um usuário cadastrado.")
public record LoginRequest(

    @Schema(example = "consulta") @NotBlank String login,
    @Schema(format = "password", accessMode = Schema.AccessMode.WRITE_ONLY,
            description = "Na demonstração, use a senha definida em APP_DEMO_PASSWORD.") @NotBlank String senha

) {}
