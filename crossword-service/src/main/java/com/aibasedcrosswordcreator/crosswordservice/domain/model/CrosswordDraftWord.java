package com.aibasedcrosswordcreator.crosswordservice.domain.model;

import lombok.Getter;

import java.util.Objects;

@Getter
public class CrosswordDraftWord {

    private final WordOrientation orientation;
    private final Point startPoint;
    private final String content;
    private final String identifier;

    public CrosswordDraftWord(
            WordOrientation orientation,
            Point startPoint,
            String content,
            String identifier
    ) {
        this.orientation = Objects.requireNonNull(orientation);
        this.startPoint = Objects.requireNonNull(startPoint);
        this.content = Objects.requireNonNull(content);
        this.identifier = Objects.requireNonNull(identifier);

        if (content.isBlank()) {
            throw new IllegalArgumentException("Word cannot be blank");
        }
    }
}
