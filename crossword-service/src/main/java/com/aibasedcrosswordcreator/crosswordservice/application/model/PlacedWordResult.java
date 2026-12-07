package com.aibasedcrosswordcreator.crosswordservice.application.model;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;

public record PlacedWordResult(
        String text,
        String identifier,
        String clue,
        String orientation,
        Coordinates coordinates
) {
    public record Coordinates(int hIndex, int wIndex) {}

    public static PlacedWordResult fromDomain(StandardCrossword.PlacedWord word) {
        return new PlacedWordResult(word.text(), word.identifier(), word.clue(),
                word.orientation().toString(), new Coordinates(word.y(), word.x()));
    }
}
