package zielinskin.preferences.api;

import jakarta.validation.constraints.NotNull;

public record Option(Integer id, @NotNull Integer optionTypeId, String name) {
}
