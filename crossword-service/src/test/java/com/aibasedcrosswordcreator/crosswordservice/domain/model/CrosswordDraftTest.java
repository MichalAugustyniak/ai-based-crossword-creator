package com.aibasedcrosswordcreator.crosswordservice.domain.model;

import com.aibasedcrosswordcreator.crosswordservice.domain.exception.CannotPlaceWordException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static com.aibasedcrosswordcreator.crosswordservice.domain.model.WordOrientation.HORIZONTAL;
import static com.aibasedcrosswordcreator.crosswordservice.domain.model.WordOrientation.VERTICAL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CrosswordDraftTest {

    private static final int HEIGHT = 10;
    private static final int WIDTH = 10;

    private CrosswordDraft draft;

    @BeforeEach
    void setUp() {
        draft = new CrosswordDraft(
                HEIGHT,
                WIDTH,
                IdentifierDisplayMode.SEPARATE_CELL
        );
    }

    @Nested
    @DisplayName("Initialization")
    class Initialization {

        @Test
        @DisplayName("Should initialize empty crossword")
        void shouldInitializeEmptyCrossword() {
            assertThat(draft.getHeight()).isEqualTo(HEIGHT);
            assertThat(draft.getWidth()).isEqualTo(WIDTH);
            assertThat(draft.getWords()).isEmpty();

            for (int h = 0; h < HEIGHT; h++) {
                for (int w = 0; w < WIDTH; w++) {
                    assertThat(draft.getCellAt(new Point(h, w)).isEmpty())
                            .isTrue();
                }
            }
        }

        @Test
        @DisplayName("Should reject invalid dimensions")
        void shouldRejectInvalidDimensions() {
            assertThatThrownBy(() ->
                    new CrosswordDraft(0, WIDTH, IdentifierDisplayMode.SEPARATE_CELL))
                    .isInstanceOf(IllegalArgumentException.class);

            assertThatThrownBy(() ->
                    new CrosswordDraft(HEIGHT, 0, IdentifierDisplayMode.SEPARATE_CELL))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Word placement")
    class WordPlacement {

        @Test
        @DisplayName("Should place word horizontally")
        void shouldPlaceWordHorizontally() {
            draft.placeWord(
                    "apple",
                    "1",
                    HORIZONTAL,
                    new Point(2, 2)
            );

            assertThat(draft.getWords()).hasSize(1);

            assertThat(draft.getCellAt(new Point(2, 2)).getContent()).isEqualTo("a");
            assertThat(draft.getCellAt(new Point(2, 3)).getContent()).isEqualTo("p");
            assertThat(draft.getCellAt(new Point(2, 4)).getContent()).isEqualTo("p");
            assertThat(draft.getCellAt(new Point(2, 5)).getContent()).isEqualTo("l");
            assertThat(draft.getCellAt(new Point(2, 6)).getContent()).isEqualTo("e");

            assertThat(draft.getCellAt(new Point(2, 1)).isIdentifier()).isTrue();
            assertThat(draft.getCellAt(new Point(2, 1)).getContent()).isEqualTo("1");
        }

        @Test
        @DisplayName("Should place word vertically")
        void shouldPlaceWordVertically() {
            draft.placeWord(
                    "cat",
                    "1",
                    VERTICAL,
                    new Point(2, 2)
            );

            assertThat(draft.getCellAt(new Point(2, 2)).getContent()).isEqualTo("c");
            assertThat(draft.getCellAt(new Point(3, 2)).getContent()).isEqualTo("a");
            assertThat(draft.getCellAt(new Point(4, 2)).getContent()).isEqualTo("t");

            assertThat(draft.getCellAt(new Point(1, 2)).isIdentifier()).isTrue();
        }

        @Test
        @DisplayName("Should normalize word to lowercase")
        void shouldNormalizeWordToLowercase() {
            draft.placeWord(
                    "APPLE",
                    "1",
                    HORIZONTAL,
                    new Point(2, 2)
            );

            assertThat(draft.getCellAt(new Point(2, 2)).getContent()).isEqualTo("a");
            assertThat(draft.getCellAt(new Point(2, 6)).getContent()).isEqualTo("e");
        }

        @Test
        @DisplayName("Should reject word exceeding crossword boundaries")
        void shouldRejectWordExceedingBoundaries() {
            assertThatThrownBy(() ->
                    draft.placeWord(
                            "apple",
                            "1",
                            HORIZONTAL,
                            new Point(2, 7)
                    ))
                    .isInstanceOf(CannotPlaceWordException.class);

            assertThat(draft.getWords()).isEmpty();
        }

        @Test
        @DisplayName("Should reject identifier exceeding crossword boundaries")
        void shouldRejectIdentifierExceedingBoundaries() {
            assertThatThrownBy(() ->
                    draft.placeWord(
                            "cat",
                            "1",
                            HORIZONTAL,
                            new Point(2, 0)
                    ))
                    .isInstanceOf(CannotPlaceWordException.class);

            assertThat(draft.getWords()).isEmpty();
        }

        @Test
        @DisplayName("Should reject blank word")
        void shouldRejectBlankWord() {
            assertThatThrownBy(() ->
                    draft.placeWord(
                            " ",
                            "1",
                            HORIZONTAL,
                            new Point(2, 2)
                    ))
                    .isInstanceOf(CannotPlaceWordException.class);
        }

        @Test
        @DisplayName("Should reject blank identifier")
        void shouldRejectBlankIdentifier() {
            assertThatThrownBy(() ->
                    draft.placeWord(
                            "apple",
                            " ",
                            HORIZONTAL,
                            new Point(2, 2)
                    ))
                    .isInstanceOf(CannotPlaceWordException.class);
        }

        @Test
        @DisplayName("Should reject duplicate identifier")
        void shouldRejectDuplicateIdentifier() {
            draft.placeWord(
                    "apple",
                    "1",
                    HORIZONTAL,
                    new Point(2, 2)
            );

            assertThatThrownBy(() ->
                    draft.placeWord(
                            "cat",
                            "1",
                            VERTICAL,
                            new Point(5, 5)
                    ))
                    .isInstanceOf(CannotPlaceWordException.class);

            assertThat(draft.getWords()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Word intersections")
    class WordIntersections {

        @Test
        @DisplayName("Should allow intersection with matching letter")
        void shouldAllowIntersectionWithMatchingLetter() {
            draft.placeWord("apple", "1", HORIZONTAL, new Point(3, 2));
            draft.placeWord("ape", "2", VERTICAL, new Point(2, 4));

            var intersection = draft.getCellAt(new Point(3, 4));

            assertThat(intersection.getContent()).isEqualTo("p");
            assertThat(intersection.getOwners()).hasSize(2);
        }

        @Test
        @DisplayName("Should reject intersection with different letter")
        void shouldRejectIntersectionWithDifferentLetter() {
            draft.placeWord(
                    "apple",
                    "1",
                    HORIZONTAL,
                    new Point(3, 2)
            );

            assertThatThrownBy(() ->
                    draft.placeWord(
                            "cat",
                            "2",
                            VERTICAL,
                            new Point(2, 4)
                    ))
                    .isInstanceOf(CannotPlaceWordException.class);

            assertThat(draft.getWords()).hasSize(1);
        }

        @Test
        @DisplayName("Should reject words touching without intersection")
        void shouldRejectWordsTouchingWithoutIntersection() {
            draft.placeWord(
                    "apple",
                    "1",
                    HORIZONTAL,
                    new Point(3, 2)
            );

            assertThatThrownBy(() ->
                    draft.placeWord(
                            "cat",
                            "2",
                            HORIZONTAL,
                            new Point(4, 2)
                    ))
                    .isInstanceOf(CannotPlaceWordException.class);

            assertThat(draft.getWords()).hasSize(1);
        }

        @Test
        @DisplayName("Should not modify crossword after failed placement")
        void shouldNotModifyCrosswordAfterFailedPlacement() {
            draft.placeWord(
                    "apple",
                    "1",
                    HORIZONTAL,
                    new Point(3, 2)
            );

            var originalContent = draft.getCellAt(new Point(3, 2)).getContent();

            assertThatThrownBy(() ->
                    draft.placeWord(
                            "cat",
                            "2",
                            VERTICAL,
                            new Point(2, 4)
                    ))
                    .isInstanceOf(CannotPlaceWordException.class);

            assertThat(draft.getCellAt(new Point(3, 2)).getContent())
                    .isEqualTo(originalContent);

            assertThat(draft.getWords()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Identifier adjacency")
    class IdentifierAdjacency {

        @Test
        @DisplayName("Should allow letter touching another word identifier")
        void shouldAllowLetterTouchingIdentifier() {
            draft.placeWord(
                    "apple",
                    "1",
                    HORIZONTAL,
                    new Point(3, 2)
            );

            draft.placeWord(
                    "cat",
                    "2",
                    VERTICAL,
                    new Point(2, 0)
            );

            assertThat(draft.getWords()).hasSize(2);
        }

        @Test
        @DisplayName("Should reject placing identifier on occupied letter")
        void shouldRejectIdentifierOnOccupiedLetter() {
            draft.placeWord(
                    "apple",
                    "1",
                    HORIZONTAL,
                    new Point(3, 2)
            );

            assertThatThrownBy(() ->
                    draft.placeWord(
                            "cat",
                            "2",
                            VERTICAL,
                            new Point(4, 2)
                    ))
                    .isInstanceOf(CannotPlaceWordException.class);

            assertThat(draft.getWords()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Identifier display modes")
    class IdentifierDisplayModes {

        @Test
        @DisplayName("Should place word without identifier cell in OUTSIDE_GRID mode")
        void shouldPlaceWordWithoutIdentifierCell() {
            var outsideGridDraft = new CrosswordDraft(
                    HEIGHT,
                    WIDTH,
                    IdentifierDisplayMode.OUTSIDE_GRID
            );

            outsideGridDraft.placeWord(
                    "apple",
                    "1",
                    HORIZONTAL,
                    new Point(3, 0)
            );

            assertThat(outsideGridDraft.getWords()).hasSize(1);
            assertThat(outsideGridDraft.getCellAt(new Point(3, 0)).getContent())
                    .isEqualTo("a");
        }

        @Test
        @DisplayName("Should allow word to start at first row in OUTSIDE_GRID mode")
        void shouldAllowWordStartingAtFirstRow() {
            var outsideGridDraft = new CrosswordDraft(
                    HEIGHT,
                    WIDTH,
                    IdentifierDisplayMode.OUTSIDE_GRID
            );

            outsideGridDraft.placeWord(
                    "cat",
                    "1",
                    HORIZONTAL,
                    new Point(0, 0)
            );

            assertThat(outsideGridDraft.getWords()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Cell access")
    class CellAccess {

        @Test
        @DisplayName("Should not allow modifying cell owners")
        void shouldNotAllowModifyingCellOwners() {
            draft.placeWord("apple", "1", HORIZONTAL, new Point(3, 2));

            var cell = draft.getCellAt(new Point(3, 2));

            assertThatThrownBy(() -> cell.getOwners().clear())
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    @DisplayName("touchesAllEdges()")
    class TouchesAllEdges {

        @Test
        @DisplayName("Should return true when words touch all four edges")
        void shouldReturnTrueWhenWordsTouchAllFourEdges() {
            // given
            var draft = new CrosswordDraft(
                    5, 5, IdentifierDisplayMode.OUTSIDE_GRID
            );

            draft.placeWord("abcde", "1", WordOrientation.HORIZONTAL, new Point(2, 0));
            draft.placeWord("aacbb", "2", WordOrientation.VERTICAL, new Point(0, 2));

            // when
            var result = draft.touchesAllEdges();

            // then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return false when not all edges are touched")
        void shouldReturnFalseWhenNotAllEdgesAreTouched() {
            // given
            var draft = new CrosswordDraft(
                    5, 5, IdentifierDisplayMode.OUTSIDE_GRID
            );

            draft.placeWord("abcde", "1", WordOrientation.HORIZONTAL, new Point(2, 0));
            draft.placeWord("acbb", "2", WordOrientation.VERTICAL, new Point(1, 2));

            // when
            var result = draft.touchesAllEdges();

            // then
            assertThat(result).isFalse();
        }
    }
}
