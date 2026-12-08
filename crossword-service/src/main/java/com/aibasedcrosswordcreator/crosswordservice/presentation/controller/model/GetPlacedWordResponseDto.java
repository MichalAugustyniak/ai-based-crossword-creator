package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model;

import com.aibasedcrosswordcreator.crosswordservice.application.model.PlacedWordResult;

public record GetPlacedWordResponseDto(
        String text,
        String identifier,
        String clue,
        String orientation,
        Coordinates coordinates
) {
    public record Coordinates(int hIndex, int wIndex) {}

    public static GetPlacedWordResponseDto fromApplication(PlacedWordResult result) {
        return new GetPlacedWordResponseDto(result.text(), result.identifier(),
                result.clue(), result.orientation(), new Coordinates(
                        result.coordinates().hIndex(), result.coordinates().wIndex()));
    }
}
