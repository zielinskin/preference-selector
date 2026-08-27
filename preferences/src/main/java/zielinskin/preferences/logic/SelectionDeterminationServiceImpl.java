package zielinskin.preferences.logic;

import org.springframework.stereotype.Service;
import zielinskin.preferences.api.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SelectionDeterminationServiceImpl implements SelectionDeterminationService {
    private final OptionSelectionResultService optionSelectionResultService;
    private final UserPreferenceService userPreferenceService;
    private final OptionService optionService;
    private final OptionTypeService optionTypeService;

    public SelectionDeterminationServiceImpl(OptionSelectionResultService optionSelectionResultService,
                                             UserPreferenceService userPreferenceService,
                                             OptionService optionService,
                                             OptionTypeService optionTypeService) {
        this.optionSelectionResultService = optionSelectionResultService;
        this.userPreferenceService = userPreferenceService;
        this.optionService = optionService;
        this.optionTypeService = optionTypeService;
    }

    @Override
    public OptionSelectionResult makeSelection(Set<Integer> userIds, String optionTypeName) {
        Integer optionTypeId = optionTypeService.findByName(optionTypeName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown option type: " + optionTypeName))
                .id();
        List<UserPreference> userPreferences = userPreferenceService.findByUserIds(userIds);

        Set<Integer> optionIds = userPreferences.stream()
                .map(UserPreference::optionId)
                .collect(Collectors.toSet());

        List<Option> options = optionService.findByIds(optionIds);

        Set<Integer> optionIdsOfType = options.stream()
                .filter(option ->
                        option.optionTypeId().equals(optionTypeId))
                .map(Option::id)
                .collect(Collectors.toSet());

        List<OptionSelectionResult> optionSelectionResults = optionSelectionResultService.findByUserIds(userIds);

        Map<Integer, Long> optionFatigue = optionSelectionResults.stream()
                .filter(optionSelectionResult ->
                        optionIdsOfType.contains(optionSelectionResult.optionId()))
                .collect(Collectors.groupingBy(OptionSelectionResult::optionId, Collectors.counting()));

        Map<Integer, Integer> optionPreferenceTotal = userPreferences.stream()
                .collect(Collectors.groupingBy(UserPreference::optionId, Collectors.summingInt(UserPreference::preferenceValue)));

        Set<Integer> necessaryOptions = userPreferences.stream()
                .filter(UserPreference::necessary)
                .map(UserPreference::optionId)
                .collect(Collectors.toSet());

        Set<Integer> validOptions;
        if(!necessaryOptions.isEmpty()) {
            validOptions = optionIdsOfType.stream()
                    .filter(necessaryOptions::contains)
                    .collect(Collectors.toSet());
        } else {
            validOptions = optionIdsOfType;
        }

        Integer preferredOptionId = null;
        Long currentPreference = null;

        for (Integer optionId : validOptions) {
            Integer preference = optionPreferenceTotal.getOrDefault(optionId, 0);
            Long fatigue = optionFatigue.getOrDefault(optionId, 0L) + 1;

            long newPreference = preference / fatigue;

            if (currentPreference == null || newPreference > currentPreference) {
                currentPreference = newPreference;
                preferredOptionId = optionId;
            }
        }

        OptionSelectionResult result = new OptionSelectionResult(null,
                LocalDate.now(),
                preferredOptionId,
                userIds);

        optionSelectionResultService.save(result);

        return result;
    }
}
