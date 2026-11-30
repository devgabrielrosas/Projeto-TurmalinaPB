package turmalina.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import turmalina.pweb3.model.enums.NivelDificuldade;
import turmalina.pweb3.model.enums.SituacaoExpedicao;

public record ExpedicaoFiltro(

    @Schema(description = "Situação da expedição.", example = "AUTORIZADA")
    SituacaoExpedicao situacao,

    @Schema(description = "Limite inferior inclusivo para o início previsto.", example = "2026-01-01T00:00:00")
    @DateTimeFormat(iso = ISO.DATE_TIME)
    LocalDateTime inicioDe,

    @Schema(description = "Limite superior inclusivo para o início previsto.", example = "2026-12-31T23:59:59")
    @DateTimeFormat(iso = ISO.DATE_TIME)
    LocalDateTime inicioAte,

    @Schema(description = "ID da caverna associada.", example = "1")
    @Positive
    Long cavernaId,

    @Schema(description = "Valor mínimo do orçamento aprovado.", example = "1500.00")
    @PositiveOrZero
    @Digits(integer = 12, fraction = 2)
    BigDecimal orcamentoMinimo,

    @Schema(description = "Dificuldade de pelo menos um dos setores da expedição.", example = "ALTO")
    NivelDificuldade dificuldadeSetor

) {}
