package com.aibasedcrosswordcreator.crosswordservice.domain.model.mapper;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.CrosswordDraft;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.IdentifierDisplayMode;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.Point;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.WordCluePair;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.WordOrientation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StandardCrosswordMapperTest {

    @Nested
    @DisplayName("Mapping crossword")
    class MappingCrossword {

        @Test
        @DisplayName("Should map crossword metadata and words")
        void shouldMapCrosswordMetadataAndWords() {
            var draft = createDraft(IdentifierDisplayMode.SEPARATE_CELL);
            draft.placeWord("apple", "1", WordOrientation.HORIZONTAL, new Point(3, 2));

            var result = StandardCrosswordMapper.mapToStandardCrossword(
                    draft,
                    List.of(new WordCluePair("apple", "A fruit")),
                    "Fruits",
                    "en",
                    "creator",
                    "provider",
                    "model"
            );

            assertThat(result.width()).isEqualTo(10);
            assertThat(result.height()).isEqualTo(10);
            assertThat(result.creator()).isEqualTo("creator");
            assertThat(result.theme()).isEqualTo("Fruits");
            assertThat(result.language()).isEqualTo("en");
            assertThat(result.provider()).isEqualTo("provider");
            assertThat(result.model()).isEqualTo("model");
            assertThat(result.identifierDisplayMode())
                    .isEqualTo(IdentifierDisplayMode.SEPARATE_CELL);

            assertThat(result.words()).containsExactly(
                    new StandardCrossword.PlacedWord(
                            2,
                            3,
                            "apple",
                            "A fruit",
                            StandardCrossword.PlacedWord.Orientation.HORIZONTAL,
                            "1"
                    )
            );
        }

        @Test
        @DisplayName("Should map vertical word coordinates and orientation")
        void shouldMapVerticalWord() {
            var draft = createDraft(IdentifierDisplayMode.OUTSIDE_GRID);
            draft.placeWord("apple", "1", WordOrientation.VERTICAL, new Point(2, 4));

            var result = StandardCrosswordMapper.mapToStandardCrossword(
                    draft,
                    List.of(new WordCluePair("apple", "A fruit")),
                    "Fruits",
                    "en",
                    "creator"
            );

            assertThat(result.words()).containsExactly(
                    new StandardCrossword.PlacedWord(
                            4,
                            2,
                            "apple",
                            "A fruit",
                            StandardCrossword.PlacedWord.Orientation.VERTICAL,
                            "1"
                    )
            );
        }

        @Test
        @DisplayName("Should map identifier display mode")
        void shouldMapIdentifierDisplayMode() {
            var draft = createDraft(IdentifierDisplayMode.OUTSIDE_GRID);

            var result = StandardCrosswordMapper.mapToStandardCrossword(
                    draft,
                    List.of(),
                    "Fruits",
                    "en",
                    "creator"
            );

            assertThat(result.identifierDisplayMode())
                    .isEqualTo(IdentifierDisplayMode.OUTSIDE_GRID);
        }

        @Test
        @DisplayName("Should allow null provider and model")
        void shouldAllowNullProviderAndModel() {
            var draft = createDraft(IdentifierDisplayMode.OUTSIDE_GRID);

            var result = StandardCrosswordMapper.mapToStandardCrossword(
                    draft,
                    List.of(),
                    "Fruits",
                    "en",
                    "creator"
            );

            assertThat(result.provider()).isNull();
            assertThat(result.model()).isNull();
        }
    }

    @Nested
    @DisplayName("Mapping word clues")
    class MappingWordClues {

        @Test
        @DisplayName("Should throw exception when clue is missing")
        void shouldThrowExceptionWhenClueIsMissing() {
            var draft = createDraft(IdentifierDisplayMode.OUTSIDE_GRID);
            draft.placeWord("apple", "1", WordOrientation.HORIZONTAL, new Point(3, 2));

            assertThatThrownBy(() ->
                    StandardCrosswordMapper.mapToStandardCrossword(
                            draft,
                            List.of(),
                            "Fruits",
                            "en",
                            "creator"
                    )
            )
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("apple");
        }

        @Test
        @DisplayName("Should map different clues for duplicate words in order")
        void shouldMapDifferentCluesForDuplicateWordsInOrder() {
            var draft = createDraft(IdentifierDisplayMode.OUTSIDE_GRID);
            draft.placeWord("apple", "1", WordOrientation.HORIZONTAL, new Point(3, 2));
            draft.placeWord("apple", "2", WordOrientation.VERTICAL, new Point(1, 4));

            var result = StandardCrosswordMapper.mapToStandardCrossword(
                    draft,
                    List.of(
                            new WordCluePair("apple", "First clue"),
                            new WordCluePair("apple", "Second clue")
                    ),
                    "Fruits",
                    "en",
                    "creator"
            );

            assertThat(result.words())
                    .extracting(StandardCrossword.PlacedWord::clue)
                    .containsExactlyInAnyOrder("First clue", "Second clue");
        }
    }

    private CrosswordDraft createDraft(IdentifierDisplayMode mode) {
        return new CrosswordDraft(10, 10, mode);
    }
}
