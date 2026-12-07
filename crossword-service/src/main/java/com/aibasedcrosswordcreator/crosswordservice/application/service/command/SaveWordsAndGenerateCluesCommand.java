package com.aibasedcrosswordcreator.crosswordservice.application.service.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Collection;

public record SaveWordsAndGenerateCluesCommand(
        @NotBlank String language,
        @NotBlank String theme,
        String provider,
        String model,
        @NotNull Collection<@NotBlank String> words
) {
}
