package zielinskin.preferences.data;

import org.springframework.data.repository.CrudRepository;

import java.util.Collection;
import java.util.List;

public interface UserPreferenceRepository extends CrudRepository<UserPreferenceEntity, Integer> {
    List<UserPreferenceEntity> findByUser_IdIn(Collection<Integer> userIds);
}
