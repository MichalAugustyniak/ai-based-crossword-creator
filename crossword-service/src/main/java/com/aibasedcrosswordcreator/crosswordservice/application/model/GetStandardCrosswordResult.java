package com.aibasedcrosswordcreator.crosswordservice.application.model;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.IdentifierDisplayMode;

import java.util.Set;

public record GetStandardCrosswordResult(
        String id,
        String theme,
        int height,
        int width,
        String language,
        String creator,
        Set<PlacedWordResult> words,
        IdentifierDisplayMode identifierDisplayMode
) {
}
