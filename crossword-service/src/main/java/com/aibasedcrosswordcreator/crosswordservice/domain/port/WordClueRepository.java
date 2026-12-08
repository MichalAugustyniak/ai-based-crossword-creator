package com.aibasedcrosswordcreator.crosswordservice.domain.port;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.WordCluePair;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.model.WordWithClue;

import java.util.List;

public interface WordClueRepository {
    List<WordCluePair> findAll(String theme, String language, int maxLength);

    List<WordCluePair> findAll(String theme, String language, String provider, String model, Integer maxLength);

    void saveAllWordsWithClues(List<WordWithClue> wordsWithClues, String theme,
                               String language, String provider, String model);

    List<WordWithClue> findWordsWithClues(List<String> words, String theme, String language, String provider, String model);
}
