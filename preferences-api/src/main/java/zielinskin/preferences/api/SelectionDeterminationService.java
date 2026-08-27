package zielinskin.preferences.api;

import java.util.Set;

public interface SelectionDeterminationService {
    OptionSelectionResult makeSelection(Set<Integer> userIds, String optionTypeName);
}
