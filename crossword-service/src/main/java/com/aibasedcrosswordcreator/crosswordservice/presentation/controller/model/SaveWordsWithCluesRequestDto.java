package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model;

import com.aibasedcrosswordcreator.crosswordservice.application.model.WordCluePairResult;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.SaveWordsWithCluesCommand;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.model.WordWithClue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SaveWordsWithCluesRequestDto(
        @NotBlank(message = "The theme cannot be blank.")
        String theme,
        @NotBlank(message = "The language cannot be blank.")
        String language,
        String provider,
        String model,
        @NotNull(message = "The word and clues collection is required.")
        List<@NotNull WordWithClueDto> wordsAndClues
) {
        public SaveWordsWithCluesCommand toApplication() {
                return new SaveWordsWithCluesCommand(theme, language,
                        provider, model, wordsAndClues.stream()
                        .map(wordWithClue ->
                                new WordCluePairResult(wordWithClue.word(), wordWithClue.clue()))
                        .toList());
        }
}
