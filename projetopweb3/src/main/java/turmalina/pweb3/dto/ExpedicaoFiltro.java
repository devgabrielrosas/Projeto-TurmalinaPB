package turmalina.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import turmalina.pweb3.model.enums.NivelDificuldade;
import turmalina.pweb3.model.enums.SituacaoExpedicao;

public record ExpedicaoFiltro(

    SituacaoExpedicao situacao,

    @DateTimeFormat(iso = ISO.DATE_TIME)
    LocalDateTime inicioDe,

    @DateTimeFormat(iso = ISO.DATE_TIME)
    LocalDateTime inicioAte,

    @Positive
    Long cavernaId,

    @PositiveOrZero
    @Digits(integer = 12, fraction = 2)
    BigDecimal orcamentoMinimo,

    NivelDificuldade dificuldadeSetor

) {}
