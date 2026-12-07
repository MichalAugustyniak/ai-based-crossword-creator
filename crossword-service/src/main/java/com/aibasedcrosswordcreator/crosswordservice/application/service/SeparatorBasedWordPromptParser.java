package com.aibasedcrosswordcreator.crosswordservice.application.service;

import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.WordWithClueDto;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class SeparatorBasedWordPromptParser implements WordPromptParser {
    @Override
    public List<String> parseGeneratedWordsToList(String textContainingWords) {
        return Arrays.stream(textContainingWords.replace(" ", "").split(",")).toList();
    }

    @Override
    public List<String> parseGeneratedCluesToList(String textContainingClues) {
        return Arrays.stream(textContainingClues.split("/-=-/")).toList();
    }

    @Override
    public List<WordWithClueDto> parseGeneratedWordsWithClues(String textContainingWordsWithClues) {
        List<String> wordCluesPairs = Arrays.stream(textContainingWordsWithClues.split("/-=-/")).toList();
        List<WordWithClueDto> wordsAndClues = new LinkedList<>();
        wordCluesPairs.forEach(w -> {
            String[] split = w.split("/#=#/");
            wordsAndClues.add(new WordWithClueDto(split[0], split[1]));
        });
        return wordsAndClues;
    }
}
