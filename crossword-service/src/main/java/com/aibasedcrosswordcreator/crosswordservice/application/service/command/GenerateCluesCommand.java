package com.aibasedcrosswordcreator.crosswordservice.application.service.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record GenerateCluesCommand(
        @NotNull List<@NotBlank String> words,
        @NotBlank String theme,
        @NotBlank String language
) {
}
