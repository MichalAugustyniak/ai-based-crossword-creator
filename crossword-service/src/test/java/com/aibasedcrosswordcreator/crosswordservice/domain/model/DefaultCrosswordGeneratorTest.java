package com.aibasedcrosswordcreator.crosswordservice.domain.model;

import com.aibasedcrosswordcreator.crosswordservice.domain.exception.CannotPlaceWordException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;


class DefaultCrosswordGeneratorTest {

    private CrosswordGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new DefaultCrosswordGenerator();
    }

    @Nested
    @DisplayName("First word placement")
    class FirstWordPlacement {

        @Test
        @DisplayName("Should place first word horizontally")
        void shouldPlaceFirstWordHorizontally() {
            var result = generator.generateCrossword(
                    List.of("apple"),
                    10,
                    10,
                    IdentifierDisplayMode.SEPARATE_CELL
            );

            assertThat(result.getWords()).hasSize(1);

            var word = result.getWords().getFirst();

            assertThat(word.getOrientation()).isEqualTo(WordOrientation.HORIZONTAL);
            assertThat(word.getContent()).isEqualTo("apple");
            assertThat(word.getStartPoint()).isEqualTo(new Point(5, 1));
            assertThat(word.getIdentifier()).isEqualTo("1");
        }

        @Test
        @DisplayName("Should place identifier in separate cell")
        void shouldPlaceIdentifierInSeparateCell() {
            var result = generator.generateCrossword(
                    List.of("apple"),
                    10,
                    10,
                    IdentifierDisplayMode.SEPARATE_CELL
            );

            var word = result.getWords().getFirst();
            var identifierCell = result.getCellAt(new Point(5, 0));

            assertThat(identifierCell.isIdentifier()).isTrue();
            assertThat(identifierCell.getContent()).isEqualTo("1");
            assertThat(identifierCell.getOwners()).contains(word);
        }

        @Test
        @DisplayName("Should place first word at first column when identifier is outside grid")
        void shouldPlaceFirstWordAtFirstColumnWhenIdentifierIsOutsideGrid() {
            var result = generator.generateCrossword(
                    List.of("apple"),
                    10,
                    10,
                    IdentifierDisplayMode.OUTSIDE_GRID
            );

            var word = result.getWords().getFirst();

            assertThat(word.getStartPoint()).isEqualTo(new Point(5, 0));
            assertThat(word.getOrientation()).isEqualTo(WordOrientation.HORIZONTAL);
        }
    }

    @Nested
    @DisplayName("Word intersections")
    class WordIntersections {

        @Test
        @DisplayName("Should place words using matching letters")
        void shouldPlaceWordsUsingMatchingLetters() {
            var result = generator.generateCrossword(
                    List.of("apple", "ape"),
                    10,
                    10,
                    IdentifierDisplayMode.OUTSIDE_GRID
            );

            assertThat(result.getWords()).hasSize(2);

            var firstWord = result.getWords().stream()
                    .filter(word -> word.getContent().equals("apple"))
                    .findFirst()
                    .orElseThrow();

            var secondWord = result.getWords().stream()
                    .filter(word -> word.getContent().equals("ape"))
                    .findFirst()
                    .orElseThrow();

            assertThat(firstWord.getOrientation())
                    .isNotEqualTo(secondWord.getOrientation());

            var intersection = result.getCellAt(
                    findIntersection(firstWord, secondWord)
            );

            assertThat(intersection.isLetter()).isTrue();
            assertThat(intersection.getOwners()).contains(firstWord, secondWord);
        }

        @Test
        @DisplayName("Should assign unique identifiers")
        void shouldAssignUniqueIdentifiers() {
            var result = generator.generateCrossword(
                    List.of("apple", "ape", "pear"),
                    15,
                    15,
                    IdentifierDisplayMode.OUTSIDE_GRID
            );

            var identifiers = result.getWords().stream()
                    .map(CrosswordDraftWord::getIdentifier)
                    .toList();

            assertThat(identifiers).doesNotHaveDuplicates();
        }
    }

    @Nested
    @DisplayName("Edge cases")
    class EdgeCases {

        @Test
        @DisplayName("Should return empty crossword for empty word list")
        void shouldReturnEmptyCrosswordForEmptyWordList() {
            var result = generator.generateCrossword(
                    List.of(),
                    10,
                    10,
                    IdentifierDisplayMode.OUTSIDE_GRID
            );

            assertThat(result.getWords()).isEmpty();
            assertThat(result.getHeight()).isEqualTo(10);
            assertThat(result.getWidth()).isEqualTo(10);
        }

        @Test
        @DisplayName("Should throw exception when no word fits as first word")
        void shouldThrowExceptionWhenNoWordFitsAsFirstWord() {
            assertThatThrownBy(() -> generator.generateCrossword(
                    List.of("verylongword"),
                    10,
                    5,
                    IdentifierDisplayMode.OUTSIDE_GRID
            )).isInstanceOf(CannotPlaceWordException.class);
        }

        @Test
        @DisplayName("Should return partially filled crossword when not all words fit")
        void shouldReturnPartiallyFilledCrosswordWhenNotAllWordsFit() {
            var result = generator.generateCrossword(
                    List.of("apple", "zzzzzzzzzzzz"),
                    10,
                    10,
                    IdentifierDisplayMode.OUTSIDE_GRID
            );

            assertThat(result.getWords()).hasSize(1);
            assertThat(result.getWords().getFirst().getContent()).isEqualTo("apple");
        }

        @Test
        @DisplayName("Should normalize words to lowercase")
        void shouldNormalizeWordsToLowercase() {
            var result = generator.generateCrossword(
                    List.of("APPLE"),
                    10,
                    10,
                    IdentifierDisplayMode.OUTSIDE_GRID
            );

            assertThat(result.getWords().getFirst().getContent()).isEqualTo("apple");
        }
    }

    @Test
    @DisplayName("Should place duplicate words as separate entries")
    void shouldPlaceDuplicateWordsAsSeparateEntries() {
        var result = generator.generateCrossword(
                List.of("apple", "apple"),
                10,
                10,
                IdentifierDisplayMode.OUTSIDE_GRID
        );

        assertThat(result.getWords()).hasSize(2);
        assertThat(result.getWords())
                .extracting(CrosswordDraftWord::getContent)
                .containsExactlyInAnyOrder("apple", "apple");
    }

    @Test
    @DisplayName("Should assign unique identifiers to placed words")
    void shouldAssignUniqueIdentifiers() {
        var result = generator.generateCrossword(
                List.of("apple", "ape", "pear"),
                15,
                15,
                IdentifierDisplayMode.OUTSIDE_GRID
        );

        var identifiers = result.getWords().stream()
                .map(CrosswordDraftWord::getIdentifier)
                .toList();

        assertThat(identifiers).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("Should return partially filled crossword when not all words fit")
    void shouldReturnPartiallyFilledCrosswordWhenNotAllWordsFit() {
        var result = generator.generateCrossword(
                List.of("apple", "zzzzzzzzzzzz"),
                10,
                10,
                IdentifierDisplayMode.OUTSIDE_GRID
        );

        assertThat(result.getWords())
                .extracting(CrosswordDraftWord::getContent)
                .contains("apple")
                .doesNotContain("zzzzzzzzzzzz");
    }

    private Point findIntersection(
            CrosswordDraftWord first,
            CrosswordDraftWord second
    ) {
        for (int i = 0; i < first.getContent().length(); i++) {
            for (int j = 0; j < second.getContent().length(); j++) {
                var firstPoint = getLetterPosition(first, i);
                var secondPoint = getLetterPosition(second, j);

                if (firstPoint.equals(secondPoint)) {
                    return firstPoint;
                }
            }
        }

        throw new AssertionError("Words do not intersect");
    }

    private Point getLetterPosition(CrosswordDraftWord word, int index) {
        var h = word.getStartPoint().hIndex();
        var w = word.getStartPoint().wIndex();

        if (word.getOrientation() == WordOrientation.HORIZONTAL) {
            w += index;
        } else {
            h += index;
        }

        return new Point(h, w);
    }
}
