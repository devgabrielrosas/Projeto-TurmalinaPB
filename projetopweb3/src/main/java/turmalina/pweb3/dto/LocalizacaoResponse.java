package turmalina.pweb3.dto;

import java.math.BigDecimal;

import turmalina.pweb3.model.enums.Datum;

public record LocalizacaoResponse(

    BigDecimal longitude,
    BigDecimal latitude,
    Datum datum

) {}
