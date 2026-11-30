package turmalina.pweb3.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token JWT para autenticar as próximas requisições.")
public record LoginResponse(

    @Schema(description = "Cole este valor em Authorize no Swagger UI.")
    String token,
    @Schema(example = "Bearer")
    String tipo,
    @Schema(description = "Tempo de validade do token em segundos.", example = "900")
    long expiresIn

) {}
