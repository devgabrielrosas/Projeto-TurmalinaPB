package turmalina.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados cadastrais para criar ou atualizar uma caverna.")
public record CavernaRequest(

    @Schema(example = "Caverna da Pedra Branca")
    @NotBlank
    @Size(max = 100)
    String nome,

    @Schema(description = "Código ambiental único da caverna.", example = "PB-CAV-001")
    @NotBlank
    @Size(max = 30)
    String codigoAmbiental,

    @Schema(example = "Cabaceiras")
    @NotBlank
    @Size(max = 60)
    String municipio,

    @Schema(example = "PB")
    @NotBlank
    @Size(min = 2, max = 2)
    String uf,

    @NotNull
    @Valid
    LocalizacaoRequest localizacao,

    @Digits(integer = 6, fraction = 2)
    BigDecimal altitude,

    @PositiveOrZero
    @Digits(integer = 8, fraction = 2)
    BigDecimal extensaoConhecida,

    LocalDate dataUltimaInspecao,

    @NotNull
    Boolean acessoPermitido

) {}
