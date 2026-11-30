package turmalina.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CavernaResponse(

    Long id,
    String nome,
    String codigoAmbiental,
    String municipio,
    String uf,
    LocalizacaoResponse localizacao,
    BigDecimal altitude,
    BigDecimal extensaoConhecida,
    LocalDate dataUltimaInspecao,
    Boolean acessoPermitido

) {}
