package com.aibasedcrosswordcreator.crosswordservice.domain.model;

import java.time.Instant;
import java.util.Set;

public record StandardCrossword(
        CrosswordId id,
        int width,
        int height,
        String creator,
        String theme,
        String language,
        String provider,
        String model,
        Set<PlacedWord> words,
        IdentifierDisplayMode identifierDisplayMode,
        Instant createdAt
) {

    public StandardCrossword {
        words = words == null ? Set.of() : Set.copyOf(words);
    }

    public StandardCrossword(
            int width,
            int height,
            String creator,
            String theme,
            String language,
            String provider,
            String model,
            Set<PlacedWord> words,
            IdentifierDisplayMode identifierDisplayMode
    ) {
        this(
                new CrosswordId(),
                width,
                height,
                creator,
                theme,
                language,
                provider,
                model,
                words,
                identifierDisplayMode,
                Instant.now()
        );
    }

    public StandardCrossword withCreator(String creator) {
        return new StandardCrossword(
                id, width, height, creator, theme,
                language, provider, model, words, identifierDisplayMode,
                createdAt
        );
    }

    public StandardCrossword withProvider(String provider) {
        return new StandardCrossword(
                id, width, height, creator, theme,
                language, provider, model, words, identifierDisplayMode,
                createdAt
        );
    }

    public StandardCrossword withModel(String model) {
        return new StandardCrossword(
                id, width, height, creator, theme,
                language, provider, model, words, identifierDisplayMode,
                createdAt
        );
    }

    public record PlacedWord(
            int x,
            int y,
            String text,
            String clue,
            Orientation orientation,
            String identifier
    ) {
        public enum Orientation {
            VERTICAL,
            HORIZONTAL
        }
    }
}
