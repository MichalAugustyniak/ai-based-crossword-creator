package com.aibasedcrosswordcreator.crosswordservice.domain.port.model;

public record WordWithClue(String word, String clue) {
    public WordWithClue {
        if (word == null || word.isBlank()) {
            throw new IllegalArgumentException("Word must be not null or blank");
        }
    }
}
