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
import java.util.NoSuchElementException;
import java.util.stream.StreamSupport;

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

    public List<UserPreference> findByIds(Collection<Integer> ids) {
        return StreamSupport.stream(repository.findAllById(ids).spliterator(), false)
                .map(mapper::mapToView)
                .toList();
    }
}
