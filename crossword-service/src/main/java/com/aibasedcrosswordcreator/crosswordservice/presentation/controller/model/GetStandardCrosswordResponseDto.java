package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.IdentifierDisplayMode;

import java.util.List;

public record GetStandardCrosswordResponseDto(
        String id,
        String theme,
        int height,
        int width,
        String language,
        String creator,
        String[][] body,
        List<GetPlacedWordResponseDto> words,
        IdentifierDisplayMode identifierDisplayMode
) {
}
