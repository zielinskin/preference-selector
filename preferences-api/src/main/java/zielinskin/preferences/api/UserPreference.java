package zielinskin.preferences.api;

import jakarta.validation.constraints.NotNull;

public record UserPreference(
        Integer id,
        @NotNull Integer userId,
        @NotNull Integer optionId,
        Integer preferenceValue,
        Boolean necessary
) {
}
