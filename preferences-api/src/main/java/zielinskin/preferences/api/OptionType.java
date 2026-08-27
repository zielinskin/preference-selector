package zielinskin.preferences.api;

import jakarta.validation.constraints.NotBlank;

public record OptionType(Integer id, @NotBlank String name) {
}
