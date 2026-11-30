package turmalina.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CavernaRequest(

    @NotBlank
    @Size(max = 100)
    String nome,

    @NotBlank
    @Size(max = 30)
    String codigoAmbiental,

    @NotBlank
    @Size(max = 60)
    String municipio,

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
