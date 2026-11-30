package turmalina.pweb3.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import turmalina.pweb3.dto.CavernaRequest;
import turmalina.pweb3.dto.CavernaResponse;
import turmalina.pweb3.model.entity.Caverna;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CavernaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "setores", ignore = true)
    Caverna paraEntidade(CavernaRequest request);

    CavernaResponse paraResposta(Caverna caverna);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "setores", ignore = true)
    void atualizar(CavernaRequest request, @MappingTarget Caverna caverna);
}
