package zielinskin.preferences.logic;

import org.springframework.stereotype.Service;
import zielinskin.common.logic.AbstractCrudService;
import zielinskin.common.logic.BiMapper;
import zielinskin.preferences.api.OptionSelectionResult;
import zielinskin.preferences.api.OptionSelectionResultService;
import zielinskin.preferences.api.User;
import zielinskin.preferences.api.UserService;
import zielinskin.preferences.data.OptionSelectionResultEntity;
import zielinskin.preferences.data.OptionSelectionResultRepository;
import zielinskin.preferences.data.UserEntity;
import zielinskin.preferences.data.UserRepository;

import java.util.Collection;
import java.util.List;

@Service
public class OptionSelectionResultServiceImpl extends
        AbstractCrudService<OptionSelectionResultEntity,
                OptionSelectionResult,
                Integer,
                OptionSelectionResultRepository>
        implements OptionSelectionResultService {
    public OptionSelectionResultServiceImpl(OptionSelectionResultRepository repository,
                                            BiMapper<OptionSelectionResult, OptionSelectionResultEntity> mapper) {
        super(repository, mapper);
    }

    @Override
    public List<OptionSelectionResult> findByUserIds(Collection<Integer> userIds) {
        return repository.findByUsers_IdIn(userIds).stream()
                .map(mapper::mapToView)
                .toList();
    }
}
