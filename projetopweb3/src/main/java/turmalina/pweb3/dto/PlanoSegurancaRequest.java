package turmalina.pweb3.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PlanoSegurancaRequest(

    @NotBlank 
    @Size(max = 10)
    String versao, 

    @NotNull 
    LocalDate dataElaboracao,

    @NotBlank 
    @Size(max = 100)
    String procedimentosEmergencia,

    @NotBlank 
    @Size(max=100)
    String pontosEncontro,

    @NotBlank 
    @Size(max = 100)
    String contatoEmergencia,

    @NotNull 
    @Positive 
    Integer tempoMaxSemComunicacao,

    @NotNull 
    Boolean equipeMedicaNecessaria

){ }
