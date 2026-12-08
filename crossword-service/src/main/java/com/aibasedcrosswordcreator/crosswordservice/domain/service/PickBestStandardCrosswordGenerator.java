package com.aibasedcrosswordcreator.crosswordservice.domain.service;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.*;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.mapper.StandardCrosswordMapper;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class PickBestStandardCrosswordGenerator {

    private final CrosswordGenerator generator;

    public StandardCrossword generate(
            List<WordCluePair> pairs,
            String theme,
            String language,
            int width,
            int height,
            int iterations,
            IdentifierDisplayMode identifierDisplayMode
    ) {
        var words = pairs.stream()
                .map(WordCluePair::word)
                .toList();

        var finalCrossword = generator.generateCrossword(
                words,
                height,
                width,
                identifierDisplayMode
        );

        for (int i = 0; i < iterations; i++) {
            var crossword = generator.generateCrossword(
                    words,
                    height,
                    width,
                    identifierDisplayMode
            );

            if (isBetter(crossword, finalCrossword)) {
                finalCrossword = crossword;
            }
        }

        return StandardCrosswordMapper.mapToStandardCrossword(
                finalCrossword,
                pairs,
                theme,
                language,
                null
        );
    }

    private boolean isBetter(CrosswordDraft candidate, CrosswordDraft current) {
        if (candidate.getWords().size() > current.getWords().size()) {
            return true;
        }

        return candidate.getWords().size() == current.getWords().size()
                && candidate.touchesAllEdges();
    }
}

