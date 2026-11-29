package turmalina.pweb3.dto;

import java.time.LocalDate;

public record PlanoSegurancaResponse(

    Long id,
    String versao,
    LocalDate dataElaboracao,
    String procedimentosEmergencia,
    String pontosEncontro,
    String contatoEmergencia,
    Integer tempoMaxSemComunicacao,
    Boolean equipeMedicaNecessaria

) {}