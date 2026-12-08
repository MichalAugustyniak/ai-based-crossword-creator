package com.aibasedcrosswordcreator.crosswordservice.domain.model;

import java.util.List;

public interface CrosswordGenerator {
    CrosswordDraft generateCrossword(
            List<String> words,
            int height,
            int width,
            IdentifierDisplayMode identifierDisplayMode
    );
}
