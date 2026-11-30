package turmalina.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import turmalina.pweb3.model.enums.SituacaoExpedicao;

public record ExpedicaoResumoResponse(

    Long id,
    String codigo,
    String titulo,
    Long cavernaId,
    String cavernaNome,
    LocalDateTime inicioPrevisto,
    LocalDateTime terminoPrevisto,
    BigDecimal orcamentoAprovado,
    SituacaoExpedicao situacao

) {}
