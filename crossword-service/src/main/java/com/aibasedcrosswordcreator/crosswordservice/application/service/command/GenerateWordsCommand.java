package com.aibasedcrosswordcreator.crosswordservice.application.service.command;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GenerateWordsCommand(
        String provider,
        String model,
        @Valid @NotNull Details details
) {
    public record Details(
            @NotBlank String theme,
            @NotBlank String language,
            int quantity,
            int maxLength
    ) { }
}
