package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model;

import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateStandardCrosswordCommand;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.IdentifierDisplayMode;
import jakarta.validation.constraints.*;

public record GenerateStandardCrosswordRequestDto(
        @Size(min = 3, max = 20,
                message = "The theme must be between 3 and 20 characters long.")
        String theme,
        @Min(value = 5, message = "The height must be at least 5")
        @Max(value = 20, message = "The height must be at most 20")
        int height,
        @Min(value = 5, message = "The width must be at least 5")
        @Max(value = 20, message = "The width must be at most 20")
        int width,
        String provider,
        String model,
        @NotBlank(message = "The language must be not blank.")
        String language,
        @NotNull(message = "The identifier display mode must be not null.")
        IdentifierDisplayMode identifierDisplayMode
) {
    public GenerateStandardCrosswordCommand toApplication() {
        return new GenerateStandardCrosswordCommand(
                theme, height, width, provider, model, language, identifierDisplayMode
        );
    }
}
