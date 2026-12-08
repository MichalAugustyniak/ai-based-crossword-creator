package com.aibasedcrosswordcreator.crosswordservice.application.model.mapper;

import com.aibasedcrosswordcreator.crosswordservice.application.model.WordCluePairResult;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.WordCluePair;

import java.util.List;

public class WordClueMapper {
    public static List<WordCluePair> mapToWordCluePair(List<WordCluePairResult> wordCluePairResults) {
        return wordCluePairResults.stream().map(wordAndClue ->
                        new WordCluePair(wordAndClue.word(), wordAndClue.word()))
                .toList();
    }
}
