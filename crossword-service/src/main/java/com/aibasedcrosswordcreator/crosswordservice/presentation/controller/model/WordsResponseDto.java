package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model;

import com.aibasedcrosswordcreator.crosswordservice.application.model.WordCluePairResult;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record WordsResponseDto(@NotNull List<@NotNull WordWithClueDto> words) {
    public static WordsResponseDto fromApplication(List<WordCluePairResult> wordsAndClues) {
        return new WordsResponseDto(wordsAndClues.stream().map(wordAndClue ->
                new WordWithClueDto(wordAndClue.word(), wordAndClue.clue()))
                .toList());
    }
}
