package zielinskin.preferences.logic;

import org.springframework.stereotype.Service;
import zielinskin.common.logic.AbstractCrudService;
import zielinskin.common.logic.BiMapper;
import zielinskin.preferences.api.Option;
import zielinskin.preferences.api.OptionService;
import zielinskin.preferences.api.User;
import zielinskin.preferences.api.UserService;
import zielinskin.preferences.data.OptionEntity;
import zielinskin.preferences.data.OptionRepository;
import zielinskin.preferences.data.UserEntity;
import zielinskin.preferences.data.UserRepository;

@Service
public class UserServiceImpl extends
        AbstractCrudService<UserEntity,
                User,
                Integer,
                UserRepository>
        implements UserService {
    public UserServiceImpl(UserRepository repository, BiMapper<User, UserEntity> mapper) {
        super(repository, mapper);
    }
}
