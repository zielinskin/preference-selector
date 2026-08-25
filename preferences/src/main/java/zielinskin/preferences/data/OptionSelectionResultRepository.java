package zielinskin.preferences.data;

import org.springframework.data.repository.CrudRepository;

import java.util.Collection;
import java.util.List;

public interface OptionSelectionResultRepository extends CrudRepository<OptionSelectionResultEntity, Integer>  {
    List<OptionSelectionResultEntity> findByUsers_IdIn(Collection<Integer> userIds);
}
