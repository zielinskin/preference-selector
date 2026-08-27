package zielinskin.preferences.logic;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import zielinskin.common.logic.BiMapper;
import zielinskin.preferences.api.Option;
import zielinskin.preferences.data.OptionEntity;
import zielinskin.preferences.data.OptionTypeEntity;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface OptionMapper extends BiMapper<Option, OptionEntity> {
    @Override
    @Mapping(target = "optionTypeId", source = "optionType.id")
    Option mapToView(OptionEntity entity);

    @Override
    @Mapping(target = "preferences", ignore = true)
    @Mapping(target = "optionType", source = "optionTypeId")
    OptionEntity mapToEntity(Option option);

    default OptionTypeEntity mapOptionTypeId(Integer optionTypeId) {
        OptionTypeEntity optionType = new OptionTypeEntity();
        optionType.setId(optionTypeId);
        return optionType;
    }
}
