package turmalina.pweb3.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.InheritConfiguration;

import turmalina.pweb3.dto.PlanoSegurancaRequest;
import turmalina.pweb3.dto.PlanoSegurancaResponse;
import turmalina.pweb3.model.entity.PlanoSeguranca;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface PlanoSegurancaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "expedicao", ignore = true)
    @Mapping(target = "mapaRota", ignore = true)
    PlanoSeguranca paraEntidade(PlanoSegurancaRequest request);

    PlanoSegurancaResponse paraResposta(PlanoSeguranca plano);

    @InheritConfiguration(name = "paraEntidade")
    void atualizar(
        PlanoSegurancaRequest request,
        @MappingTarget PlanoSeguranca plano
    );
}