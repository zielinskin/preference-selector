package zielinskin.preferences.logic;

import org.springframework.stereotype.Service;
import zielinskin.common.logic.AbstractCrudService;
import zielinskin.common.logic.BiMapper;
import zielinskin.preferences.api.OptionType;
import zielinskin.preferences.api.OptionTypeService;
import zielinskin.preferences.data.OptionTypeEntity;
import zielinskin.preferences.data.OptionTypeRepository;

import java.util.Optional;

@Service
public class OptionTypeServiceImpl extends
        AbstractCrudService<OptionTypeEntity, OptionType, Integer, OptionTypeRepository>
        implements OptionTypeService {

    public OptionTypeServiceImpl(OptionTypeRepository repository,
                                 BiMapper<OptionType, OptionTypeEntity> mapper) {
        super(repository, mapper);
    }

    @Override
    public Optional<OptionType> findByName(String name) {
        return repository.findByNameIgnoreCase(name.trim())
                .map(mapper::mapToView);
    }
}
