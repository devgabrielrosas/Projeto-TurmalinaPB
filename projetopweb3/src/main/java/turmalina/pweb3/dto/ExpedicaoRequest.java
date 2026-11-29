package turmalina.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import turmalina.pweb3.model.enums.SituacaoExpedicao;

public record ExpedicaoRequest(

    @NotBlank
    @Size(max = 10)
    String codigo,

    @NotBlank
    @Size(max = 50)
    String titulo,

    @NotBlank
    @Size(max = 100)
    String objetivo,

    @NotNull
    LocalDateTime inicioPrevisto,

    @NotNull
    LocalDateTime terminoPrevisto,

    @NotNull
    @PositiveOrZero
    @Digits(integer = 12, fraction = 2)
    BigDecimal orcamentoAprovado,

    @PositiveOrZero
    @Digits(integer = 12, fraction = 2)
    BigDecimal custoRealizado,

    @NotNull
    @Positive
    Integer maxParticipantes,

    @NotNull
    SituacaoExpedicao situacao,

    @NotNull
    Boolean cancelamentoEmergencial,

    @NotNull
    @Positive
    Long cavernaId,

    Set<@NotNull @Positive Long> setoresIds,

    @NotNull
    @Valid
    PlanoSegurancaRequest planoSeguranca

) {}