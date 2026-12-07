package com.aibasedcrosswordcreator.crosswordservice.domain.model;

public record WordCluePair(String word, String clue) {
    public WordCluePair {
        if (word == null || word.isBlank()) {
            throw new IllegalArgumentException("Word must be not null or blank");
        }
        if (clue == null || clue.isBlank()) {
            throw new IllegalArgumentException("Clue must be not null or blank");
        }
    }
}
