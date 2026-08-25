package zielinskin.preferences.logic;

import org.springframework.stereotype.Service;
import zielinskin.common.logic.AbstractCrudService;
import zielinskin.common.logic.BiMapper;
import zielinskin.preferences.api.Option;
import zielinskin.preferences.api.OptionService;
import zielinskin.preferences.data.OptionEntity;
import zielinskin.preferences.data.OptionRepository;

@Service
public class OptionServiceImpl extends
        AbstractCrudService<OptionEntity,
                Option,
                Integer,
                OptionRepository>
        implements OptionService {
    public OptionServiceImpl(OptionRepository repository, BiMapper<Option, OptionEntity> mapper) {
        super(repository, mapper);
    }
}
