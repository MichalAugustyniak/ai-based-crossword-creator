package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model;

import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateWordsCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GenerateWordsRequestDto(
        @NotBlank(message = "The provider must not be blank.") String provider,
        @NotBlank(message = "The model must not be blank.") String model,
        @Valid
        @NotNull(message = "The details are required.")
        GenerateWordsDetailsRequestDto details
) {
    public GenerateWordsCommand toApplication() {
        return new GenerateWordsCommand(provider, model,
                new GenerateWordsCommand.Details(details.theme(),
                        details.language(), details.quantity(), details.maxLength()));
    }
}
