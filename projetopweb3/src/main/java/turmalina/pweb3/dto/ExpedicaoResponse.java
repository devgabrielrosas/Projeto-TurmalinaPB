package turmalina.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import turmalina.pweb3.model.enums.SituacaoExpedicao;

public record ExpedicaoResponse(

    Long id,
    String codigo,
    String titulo,
    String objetivo,
    LocalDateTime inicioPrevisto,
    LocalDateTime terminoPrevisto,
    BigDecimal orcamentoAprovado,
    BigDecimal custoRealizado,
    Integer maxParticipantes,
    SituacaoExpedicao situacao,
    Boolean cancelamentoEmergencial,
    Long cavernaId,
    String cavernaNome,
    Set<Long> setoresIds,
    PlanoSegurancaResponse planoSeguranca

) { 

}