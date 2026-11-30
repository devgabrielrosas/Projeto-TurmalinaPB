package turmalina.pweb3.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.InheritConfiguration;

import turmalina.pweb3.dto.ExpedicaoRequest;
import turmalina.pweb3.dto.ExpedicaoResponse;
import turmalina.pweb3.model.entity.Expedicao;
import turmalina.pweb3.model.entity.Setor;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.ERROR,
    uses = PlanoSegurancaMapper.class
)
public interface ExpedicaoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "caverna", ignore = true)
    @Mapping(target = "setores", ignore = true)
    @Mapping(target = "planoSeguranca", ignore = true)
    Expedicao paraEntidade(ExpedicaoRequest request);

    @Mapping(source = "caverna.id", target = "cavernaId")
    @Mapping(source = "caverna.nome", target = "cavernaNome")
    @Mapping(source = "setores", target = "setoresIds")
    ExpedicaoResponse paraResposta(Expedicao expedicao);

    @InheritConfiguration(name = "paraEntidade")
    void atualizar(
        ExpedicaoRequest request,
        @MappingTarget Expedicao expedicao
    );

    default Long mapearSetor(Setor setor) {
        return setor.getId();
    }
}