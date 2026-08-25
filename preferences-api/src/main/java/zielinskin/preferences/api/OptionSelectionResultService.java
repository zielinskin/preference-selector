package zielinskin.preferences.api;

import zielinskin.common.logic.CrudService;

import java.util.Collection;
import java.util.List;

public interface OptionSelectionResultService extends CrudService<OptionSelectionResult, Integer> {

    List<OptionSelectionResult> findByUserIds(Collection<Integer> userIds);
}
