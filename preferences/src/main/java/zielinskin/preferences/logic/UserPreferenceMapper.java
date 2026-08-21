package zielinskin.preferences.logic;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import zielinskin.common.logic.BiMapper;
import zielinskin.preferences.api.UserPreference;
import zielinskin.preferences.data.OptionEntity;
import zielinskin.preferences.data.UserEntity;
import zielinskin.preferences.data.UserPreferenceEntity;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface UserPreferenceMapper extends BiMapper<UserPreference, UserPreferenceEntity> {
    @Override
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "optionId", source = "option.id")
    UserPreference mapToView(UserPreferenceEntity entity);

    @Override
    @Mapping(target = "user", source = "userId")
    @Mapping(target = "option", source = "optionId")
    UserPreferenceEntity mapToEntity(UserPreference preference);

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
