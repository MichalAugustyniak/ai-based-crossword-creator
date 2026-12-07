package com.aibasedcrosswordcreator.crosswordservice.application.model;

import jakarta.validation.constraints.NotBlank;

public record WordCluePairResult(@NotBlank String word, @NotBlank String clue) {
}
