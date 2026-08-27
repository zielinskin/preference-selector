package zielinskin.preferences.data;

import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface OptionTypeRepository extends CrudRepository<OptionTypeEntity, Integer> {
    Optional<OptionTypeEntity> findByNameIgnoreCase(String name);
}
