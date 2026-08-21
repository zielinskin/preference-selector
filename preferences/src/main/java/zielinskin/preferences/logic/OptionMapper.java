package zielinskin.preferences.logic;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import zielinskin.common.logic.BiMapper;
import zielinskin.preferences.api.Option;
import zielinskin.preferences.data.OptionEntity;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface OptionMapper extends BiMapper<Option, OptionEntity> {
    @Override
    Option mapToView(OptionEntity entity);

    @Override
    @Mapping(target = "preferences", ignore = true)
    OptionEntity mapToEntity(Option option);
}
