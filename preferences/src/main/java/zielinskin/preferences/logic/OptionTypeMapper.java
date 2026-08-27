package zielinskin.preferences.logic;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import zielinskin.common.logic.BiMapper;
import zielinskin.preferences.api.OptionType;
import zielinskin.preferences.data.OptionTypeEntity;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface OptionTypeMapper extends BiMapper<OptionType, OptionTypeEntity> {
    @Override
    OptionType mapToView(OptionTypeEntity entity);

    @Override
    @Mapping(target = "options", ignore = true)
    OptionTypeEntity mapToEntity(OptionType optionType);
}
