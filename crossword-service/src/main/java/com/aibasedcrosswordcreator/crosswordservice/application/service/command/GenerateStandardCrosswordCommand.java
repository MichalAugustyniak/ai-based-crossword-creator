package com.aibasedcrosswordcreator.crosswordservice.application.service.command;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.IdentifierDisplayMode;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GenerateStandardCrosswordCommand(
        @NotBlank String theme,
        int height,
        int width,
        String provider,
        String model,
        @NotBlank String language,
        @NotNull IdentifierDisplayMode identifierDisplayMode
) {
}
