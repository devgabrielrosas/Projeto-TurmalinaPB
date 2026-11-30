package turmalina.pweb3.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import turmalina.pweb3.dto.ErroResposta;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "API TurmalinaPB",
        version = "1.0",
        description = "Gerencia cavernas, expedições científicas e mapas de segurança.",
        contact = @Contact(name = "Equipe TurmalinaPB")))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {

    @Bean
    public OpenAPI respostasOpenApi() {
        Components componentes = new Components()
                .schemas(ModelConverters.getInstance().readAll(ErroResposta.class))
                .addResponses("DadosInvalidos", erro("Corpo, parâmetro ou arquivo inválido."))
                .addResponses("NaoAutenticado", erro("Credenciais inválidas ou token Bearer ausente, inválido ou expirado."))
                .addResponses("AcessoNegado", erro("O perfil autenticado não tem permissão para a operação."))
                .addResponses("NaoEncontrado", erro("O recurso solicitado não existe."))
                .addResponses("Conflito", erro("Código duplicado ou vínculo que impede a operação."))
                .addResponses("ArquivoGrande", erro("O arquivo excede 10 MB ou a requisição excede 11 MB."));
        return new OpenAPI().components(componentes);
    }

    private ApiResponse erro(String descricao) {
        var json = new io.swagger.v3.oas.models.media.MediaType()
                .schema(new Schema<>().$ref("#/components/schemas/ErroResposta"));
        return new ApiResponse().description(descricao)
                .content(new Content().addMediaType(MediaType.APPLICATION_JSON_VALUE, json));
    }
}
