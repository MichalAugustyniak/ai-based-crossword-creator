package com.aibasedcrosswordcreator.crosswordservice.domain.model;

import com.aibasedcrosswordcreator.crosswordservice.domain.exception.CannotPlaceWordException;

import java.util.*;
import java.util.stream.Collectors;

public class DefaultCrosswordGenerator implements CrosswordGenerator {

    @Override
    public CrosswordDraft generateCrossword(
            List<String> words,
            int height,
            int width,
            IdentifierDisplayMode identifierDisplayMode
    ) {
        Objects.requireNonNull(words, "Words cannot be null");
        Objects.requireNonNull(identifierDisplayMode, "Identifier display mode cannot be null");

        var crossword = new CrosswordDraft(
                height,
                width,
                identifierDisplayMode
        );

        if (words.isEmpty()) {
            return crossword;
        }

        var wordsToPlace = words.stream()
                .map(word -> {
                    Objects.requireNonNull(word, "Word cannot be null");

                    if (word.isBlank()) {
                        throw new IllegalArgumentException("Word cannot be blank");
                    }

                    return word.toLowerCase(Locale.ROOT);
                })
                .collect(Collectors.toCollection(ArrayList::new));

        var firstWordStartColumn = identifierDisplayMode
                == IdentifierDisplayMode.SEPARATE_CELL ? 1 : 0;

        var firstWordStartPoint = new Point(
                height / 2,
                firstWordStartColumn
        );

        var firstWordCandidates = wordsToPlace.stream()
                .filter(word -> word.length() <= width - firstWordStartColumn)
                .collect(Collectors.toCollection(ArrayList::new));

        Collections.shuffle(firstWordCandidates);

        placeFirstWord(crossword, firstWordCandidates, wordsToPlace, firstWordStartPoint);

        Collections.shuffle(wordsToPlace);

        var maxAttempts = (long) wordsToPlace.size() * wordsToPlace.size();

        for (long attempt = 0; attempt < maxAttempts && !wordsToPlace.isEmpty(); attempt++) {
            var word = wordsToPlace.getFirst();

            try {
                findPlaceAndPutWord(crossword, word);
                wordsToPlace.removeFirst();
            } catch (CannotPlaceWordException exception) {
                wordsToPlace.addLast(wordsToPlace.removeFirst());
            }
        }

        return crossword;
    }

    private void placeFirstWord(
            CrosswordDraft crossword,
            List<String> candidates,
            List<String> wordsToPlace,
            Point startPoint
    ) {
        for (var candidate : candidates) {
            try {
                crossword.placeWord(
                        candidate,
                        "1",
                        WordOrientation.HORIZONTAL,
                        startPoint
                );

                wordsToPlace.remove(candidate);
                return;
            } catch (CannotPlaceWordException ignored) {
                // Try another candidate.
            }
        }

        throw new CannotPlaceWordException(
                "No first word could be placed in the crossword"
        );
    }

    private void findPlaceAndPutWord(
            CrosswordDraft crossword,
            String wordToPlace
    ) {
        if (crossword.getWords().isEmpty()) {
            throw new CannotPlaceWordException(
                    "Cannot place a word in an empty crossword"
            );
        }

        for (var placedWord : crossword.getWords()) {
            for (int i = 0; i < placedWord.getContent().length(); i++) {
                var character = placedWord.getContent().charAt(i);
                var index = wordToPlace.indexOf(character);

                while (index != -1) {
                    var startPoint = getIntersectionStartPoint(
                            placedWord,
                            i,
                            index
                    );

                    var orientation = getOppositeOrientation(
                            placedWord.getOrientation()
                    );

                    try {
                        crossword.placeWord(
                                wordToPlace,
                                String.valueOf(crossword.getWords().size() + 1),
                                orientation,
                                startPoint
                        );

                        return;
                    } catch (CannotPlaceWordException ignored) {
                        // Try another possible intersection.
                    }

                    index = wordToPlace.indexOf(character, index + 1);
                }
            }
        }

        throw new CannotPlaceWordException(
                "Word cannot be placed in the crossword body"
        );
    }

    private Point getIntersectionStartPoint(
            CrosswordDraftWord placedWord,
            int placedWordCharacterIndex,
            int newWordCharacterIndex
    ) {
        var h = placedWord.getStartPoint().hIndex();
        var w = placedWord.getStartPoint().wIndex();

        if (placedWord.getOrientation() == WordOrientation.VERTICAL) {
            return new Point(
                    h + placedWordCharacterIndex,
                    w - newWordCharacterIndex
            );
        }

        return new Point(
                h - newWordCharacterIndex,
                w + placedWordCharacterIndex
        );
    }

    private WordOrientation getOppositeOrientation(WordOrientation orientation) {
        return orientation == WordOrientation.HORIZONTAL
                ? WordOrientation.VERTICAL
                : WordOrientation.HORIZONTAL;
    }
}
