package com.aibasedcrosswordcreator.crosswordservice.application.service.command;

import com.aibasedcrosswordcreator.crosswordservice.application.model.WordCluePairResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SaveWordsWithCluesCommand(
        @NotBlank String theme,
        @NotBlank String language,
        String provider,
        String model,
        @NotNull List<@Valid @NotNull WordCluePairResult> wordsAndClues
) {
}
