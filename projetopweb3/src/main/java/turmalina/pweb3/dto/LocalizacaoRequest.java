package turmalina.pweb3.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import turmalina.pweb3.model.enums.Datum;

@Schema(description = "Coordenadas geográficas em graus decimais e datum de referência.")
public record LocalizacaoRequest(

    @Schema(example = "-36.757100")
    @NotNull
    @DecimalMin("-180")
    @DecimalMax("180")
    @Digits(integer = 3, fraction = 6)
    BigDecimal longitude,

    @Schema(example = "-6.756400")
    @NotNull
    @DecimalMin("-90")
    @DecimalMax("90")
    @Digits(integer = 3, fraction = 6)
    BigDecimal latitude,

    @Schema(example = "SIRGAS2000")
    @NotNull
    Datum datum

) {}
