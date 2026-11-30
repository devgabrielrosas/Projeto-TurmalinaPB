package turmalina.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import turmalina.pweb3.model.enums.SituacaoExpedicao;

@Schema(description = "Dados para criar ou atualizar uma expedição e seu plano de segurança.")
public record ExpedicaoRequest(

    @Schema(description = "Código único da expedição.", example = "EXP-101")
    @NotBlank
    @Size(max = 10)
    String codigo,

    @Schema(example = "Levantamento na Galeria Leste")
    @NotBlank
    @Size(max = 50)
    String titulo,

    @Schema(example = "Registrar as condições ambientais do setor.")
    @NotBlank
    @Size(max = 100)
    String objetivo,

    @Schema(example = "2026-12-10T08:00:00")
    @NotNull
    LocalDateTime inicioPrevisto,

    @Schema(example = "2026-12-10T17:00:00")
    @NotNull
    LocalDateTime terminoPrevisto,

    @Schema(example = "4500.00")
    @NotNull
    @PositiveOrZero
    @Digits(integer = 12, fraction = 2)
    BigDecimal orcamentoAprovado,

    @PositiveOrZero
    @Digits(integer = 12, fraction = 2)
    BigDecimal custoRealizado,

    @Schema(example = "6")
    @NotNull
    @Positive
    Integer maxParticipantes,

    @Schema(example = "PLANEJADA")
    @NotNull
    SituacaoExpedicao situacao,

    @NotNull
    Boolean cancelamentoEmergencial,

    @Schema(description = "ID de uma caverna cadastrada.", example = "1")
    @NotNull
    @Positive
    Long cavernaId,

    @Schema(description = "IDs dos setores da caverna abrangidos pela expedição.", example = "[]")
    Set<@NotNull @Positive Long> setoresIds,

    @NotNull
    @Valid
    PlanoSegurancaRequest planoSeguranca

) {}
