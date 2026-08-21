package zielinskin.preferences.logic;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import zielinskin.common.logic.BiMapper;
import zielinskin.preferences.api.User;
import zielinskin.preferences.data.UserEntity;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface UserMapper extends BiMapper<User, UserEntity> {
    @Override
    User mapToView(UserEntity entity);

    @Override
    @Mapping(target = "preferences", ignore = true)
    @Mapping(target = "selectionResults", ignore = true)
    UserEntity mapToEntity(User user);
}
