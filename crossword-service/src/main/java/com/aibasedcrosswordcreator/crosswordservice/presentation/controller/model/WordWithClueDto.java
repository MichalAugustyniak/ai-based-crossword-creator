package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model;

import jakarta.validation.constraints.NotBlank;

public record WordWithClueDto(
        @NotBlank(message = "The word cannot be blank.")
        String word,
        @NotBlank(message = "The clue cannot be blank.")
        String clue
) {
}
