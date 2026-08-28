package zielinskin.preferences.logic;

import org.springframework.stereotype.Service;
import zielinskin.preferences.api.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

        Map<Integer, Set<Integer>> necessaryOptionsByUser = userPreferences.stream()
                .filter(UserPreference::necessary)
                .collect(
                        Collectors.groupingBy(UserPreference::userId,
                                Collectors.mapping(
                                        UserPreference::optionId,
                                        Collectors.toSet())));

        Map<Integer, Long> optionFatigue = optionSelectionResults.stream()
                .flatMap(result -> result.userIds().stream()
                        .filter(id -> Optional.ofNullable(necessaryOptionsByUser.get(id))
                                .map(opIds ->
                                        !opIds.contains(result.optionId()))
                                .orElse(true))
                        .map(id -> new UserToResult(id, result)))
                .collect(Collectors.groupingBy(userToResult ->
                        userToResult.result.optionId(), Collectors.counting()));

        Map<Integer, Integer> userPreferenceTotal = userPreferences.stream()
                .collect(Collectors.groupingBy(UserPreference::userId,
                        Collectors.summingInt(UserPreference::preferenceValue)));

        Map<Integer, Double> userPreferenceMultipliers = userPreferenceTotal.entrySet().stream()
                .filter(entry -> entry.getValue() != null && entry.getValue() > 0)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> 20d / entry.getValue()));

        Map<Integer, Double> optionPreferenceTotal = userPreferences.stream()
                .collect(Collectors.groupingBy(UserPreference::optionId,
                        Collectors.summingDouble(userPreference -> {
                            Integer preferenceValue = userPreference.preferenceValue();
                            double multiplierBaseValue = Optional.ofNullable(userPreferenceMultipliers.get(userPreference.userId())).
                                    orElse(1d);
                            Boolean optionIsNecessary = Optional.ofNullable(necessaryOptionsByUser.get(userPreference.userId()))
                                    .map(necOpIds ->
                                            necOpIds.contains(userPreference.optionId()))
                                    .orElse(false);
                            double multiplierValue;
                            if(optionIsNecessary) {
                                multiplierValue = Math.min(2d, multiplierBaseValue);
                            } else {
                                multiplierValue = Math.min(1d, multiplierBaseValue);
                            }
                            return multiplierValue * preferenceValue;
                        })));

        Integer preferredOptionId = null;
        Double currentPreference = null;

        for (Integer optionId : optionIdsOfType) {
            Double preference = optionPreferenceTotal.getOrDefault(optionId, 0d);
            Long fatigue = optionFatigue.getOrDefault(optionId, 0L) + 1;

            double newPreference = preference / fatigue;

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

    private record UserToResult(Integer userId, OptionSelectionResult result){}
}
