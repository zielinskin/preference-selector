package zielinskin.preferences.logic;

import org.springframework.stereotype.Service;
import zielinskin.common.logic.AbstractCrudService;
import zielinskin.common.logic.BiMapper;
import zielinskin.preferences.api.UserPreference;
import zielinskin.preferences.api.UserPreferenceService;
import zielinskin.preferences.data.UserPreferenceEntity;
import zielinskin.preferences.data.UserPreferenceRepository;

import java.util.Collection;
import java.util.List;

@Service
class UserPreferenceServiceImpl extends
        AbstractCrudService<UserPreferenceEntity,
                UserPreference,
                Integer,
                UserPreferenceRepository>
        implements UserPreferenceService {

    public UserPreferenceServiceImpl(UserPreferenceRepository repository, BiMapper<UserPreference, UserPreferenceEntity> mapper) {
        super(repository, mapper);
    }

    public List<UserPreference> findByUserIds(Collection<Integer> userIds) {
        return repository.findByUser_IdIn(userIds).stream()
                .map(mapper::mapToView)
                .toList();
    }
}
