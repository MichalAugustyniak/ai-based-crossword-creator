package com.aibasedcrosswordcreator.crosswordservice.application.service;

import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.WordWithClueDto;

import java.util.List;

public interface WordPromptParser {
    List<String> parseGeneratedWordsToList(String textContainingWords);

    List<String> parseGeneratedCluesToList(String textContainingClues);

    List<WordWithClueDto> parseGeneratedWordsWithClues(String textContainingWordsWithClues);
}
