package com.aibasedcrosswordcreator.crosswordservice.application.model.mapper;

import com.aibasedcrosswordcreator.crosswordservice.application.model.PlacedWordResult;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;

import java.util.Set;
import java.util.stream.Collectors;

public class PlacedWordResultMapper {
    public static Set<PlacedWordResult> mapToPlacedWordResults(Set<StandardCrossword.PlacedWord> placedWords) {
        return placedWords.stream()
                .map(PlacedWordResult::fromDomain)
                .collect(Collectors.toSet());
    }
}
