package zielinskin.preferences.api;

import zielinskin.common.logic.CrudService;

import java.util.Collection;
import java.util.List;

public interface UserPreferenceService extends CrudService<UserPreference, Integer> {
    List<UserPreference> findByUserIds(Collection<Integer> userIds);
}
