package zielinskin.preferences.api;

import zielinskin.common.logic.CrudService;

import java.util.Optional;

public interface OptionTypeService extends CrudService<OptionType, Integer> {
    Optional<OptionType> findByName(String name);
}
