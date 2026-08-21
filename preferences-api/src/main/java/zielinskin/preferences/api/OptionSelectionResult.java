package zielinskin.preferences.api;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Set;

public record OptionSelectionResult(
        Integer id,
        LocalDate date,
        @NotNull Integer optionId,
        @NotNull Set<@NotNull Integer> userIds
) {
}
