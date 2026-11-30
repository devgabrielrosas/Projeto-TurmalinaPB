package turmalina.pweb3.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados do plano de segurança da expedição. O mapa tem um endpoint de upload próprio.")
public record PlanoSegurancaRequest(

    @Schema(example = "1.0")
    @NotBlank 
    @Size(max = 10)
    String versao, 

    @Schema(example = "2026-11-30")
    @NotNull 
    LocalDate dataElaboracao,

    @Schema(example = "Retornar pela rota de entrada e acionar o resgate.")
    @NotBlank 
    @Size(max = 100)
    String procedimentosEmergencia,

    @Schema(example = "Entrada principal da caverna")
    @NotBlank 
    @Size(max=100)
    String pontosEncontro,

    @Schema(example = "Bombeiros: 193")
    @NotBlank 
    @Size(max = 100)
    String contatoEmergencia,

    @Schema(example = "30")
    @NotNull 
    @Positive 
    Integer tempoMaxSemComunicacao,

    @NotNull 
    Boolean equipeMedicaNecessaria

){ }
