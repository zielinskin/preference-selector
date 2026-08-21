package zielinskin.preferences.logic;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.ReportingPolicy;
import zielinskin.common.logic.BiMapper;
import zielinskin.preferences.api.OptionSelectionResult;
import zielinskin.preferences.data.OptionEntity;
import zielinskin.preferences.data.OptionSelectionResultEntity;
import zielinskin.preferences.data.UserEntity;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        nullValueIterableMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT,
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface OptionSelectionResultMapper
        extends BiMapper<OptionSelectionResult, OptionSelectionResultEntity> {
    @Override
    @Mapping(target = "optionId", source = "option.id")
    @Mapping(target = "userIds", source = "users")
    OptionSelectionResult mapToView(OptionSelectionResultEntity entity);

    @Override
    @Mapping(target = "option", source = "optionId")
    @Mapping(target = "users", source = "userIds")
    OptionSelectionResultEntity mapToEntity(OptionSelectionResult result);

    default Integer mapUserId(UserEntity user) {
        return user.getId();
    }

    default UserEntity mapUserId(Integer userId) {
        UserEntity user = new UserEntity();
        user.setId(userId);
        return user;
    }

    default OptionEntity mapOptionId(Integer optionId) {
        OptionEntity option = new OptionEntity();
        option.setId(optionId);
        return option;
    }
}
