package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.mapper;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordResult;
import com.aibasedcrosswordcreator.crosswordservice.application.model.PlacedWordResult;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.IdentifierDisplayMode;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.GetPlacedWordResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class GetStandardCrosswordResponseDtoMapperImplTest {

    private static final int HEIGHT = 5;
    private static final int WIDTH = 7;

    private GetStandardCrosswordResponseDtoMapperImpl mapper;

    @BeforeEach
    void setUp() {
        mapper = new GetStandardCrosswordResponseDtoMapperImpl();
    }

    @Nested
    @DisplayName("Mapping crossword body")
    class MappingCrosswordBody {

        @Test
        @DisplayName("Should map horizontal word with separate identifier cell")
        void shouldMapHorizontalWordWithSeparateIdentifierCell() {
            var result = createResult(
                    IdentifierDisplayMode.SEPARATE_CELL,
                    Set.of(createWord(
                            "apple",
                            "1",
                            "A fruit",
                            "HORIZONTAL",
                            2,
                            2
                    ))
            );

            var response = mapper.map(result);

            assertThat(response.body()).hasDimensions(HEIGHT, WIDTH);
            assertThat(response.body()[2])
                    .containsExactly(null, "1", "a", "p", "p", "l", "e");
        }

        @Test
        @DisplayName("Should map vertical word with separate identifier cell")
        void shouldMapVerticalWordWithSeparateIdentifierCell() {
            var result = createResult(
                    IdentifierDisplayMode.SEPARATE_CELL,
                    Set.of(createWord(
                            "cat",
                            "1",
                            "An animal",
                            "VERTICAL",
                            2,
                            3
                    ))
            );

            var response = mapper.map(result);

            assertThat(response.body()).hasDimensions(HEIGHT, WIDTH);
            assertThat(response.body()[1][3]).isEqualTo("1");
            assertThat(response.body()[2][3]).isEqualTo("c");
            assertThat(response.body()[3][3]).isEqualTo("a");
            assertThat(response.body()[4][3]).isEqualTo("t");
        }

        @Test
        @DisplayName("Should map horizontal word without identifier cell")
        void shouldMapHorizontalWordWithoutIdentifierCell() {
            var result = createResult(
                    IdentifierDisplayMode.OUTSIDE_GRID,
                    Set.of(createWord(
                            "apple",
                            "1",
                            "A fruit",
                            "HORIZONTAL",
                            2,
                            1
                    ))
            );

            var response = mapper.map(result);

            assertThat(response.body()).hasDimensions(HEIGHT, WIDTH);
            assertThat(response.body()[2])
                    .containsExactly(null, "a", "p", "p", "l", "e", null);
        }

        @Test
        @DisplayName("Should map vertical word without identifier cell")
        void shouldMapVerticalWordWithoutIdentifierCell() {
            var result = createResult(
                    IdentifierDisplayMode.OUTSIDE_GRID,
                    Set.of(createWord(
                            "cat",
                            "1",
                            "An animal",
                            "VERTICAL",
                            1,
                            2
                    ))
            );

            var response = mapper.map(result);

            assertThat(response.body()).hasDimensions(HEIGHT, WIDTH);
            assertThat(response.body()[1][2]).isEqualTo("c");
            assertThat(response.body()[2][2]).isEqualTo("a");
            assertThat(response.body()[3][2]).isEqualTo("t");
            assertThat(response.body()[0][2]).isNull();
        }
    }

    @Nested
    @DisplayName("Mapping response metadata")
    class MappingResponseMetadata {

        @Test
        @DisplayName("Should map crossword metadata")
        void shouldMapCrosswordMetadata() {
            var result = createResult(
                    IdentifierDisplayMode.OUTSIDE_GRID,
                    Set.of()
            );

            var response = mapper.map(result);

            assertThat(response.id()).isEqualTo("crossword-id");
            assertThat(response.theme()).isEqualTo("Fruits");
            assertThat(response.height()).isEqualTo(HEIGHT);
            assertThat(response.width()).isEqualTo(WIDTH);
            assertThat(response.language()).isEqualTo("en");
            assertThat(response.creator()).isEqualTo("creator");
            assertThat(response.identifierDisplayMode())
                    .isEqualTo(IdentifierDisplayMode.OUTSIDE_GRID);
        }

        @Test
        @DisplayName("Should map placed words")
        void shouldMapPlacedWords() {
            var word = createWord(
                    "apple",
                    "1",
                    "A fruit",
                    "HORIZONTAL",
                    2,
                    1
            );

            var result = createResult(
                    IdentifierDisplayMode.OUTSIDE_GRID,
                    Set.of(word)
            );

            var response = mapper.map(result);

            assertThat(response.words()).containsExactly(
                    new GetPlacedWordResponseDto(
                            "apple",
                            "1",
                            "A fruit",
                            "HORIZONTAL",
                            new GetPlacedWordResponseDto.Coordinates(2, 1)
                    )
            );
        }

        @Test
        @DisplayName("Should return empty body for crossword without words")
        void shouldReturnEmptyBodyForCrosswordWithoutWords() {
            var result = createResult(
                    IdentifierDisplayMode.OUTSIDE_GRID,
                    Set.of()
            );

            var response = mapper.map(result);

            assertThat(response.body()).hasDimensions(HEIGHT, WIDTH);

            for (var row : response.body()) {
                assertThat(row)
                        .hasSize(WIDTH)
                        .containsOnlyNulls();
            }

            assertThat(response.words()).isEmpty();
        }
    }

    private GetStandardCrosswordResult createResult(
            IdentifierDisplayMode identifierDisplayMode,
            Set<PlacedWordResult> words
    ) {
        return new GetStandardCrosswordResult(
                "crossword-id",
                "Fruits",
                HEIGHT,
                WIDTH,
                "en",
                "creator",
                words,
                identifierDisplayMode
        );
    }

    private PlacedWordResult createWord(
            String text,
            String identifier,
            String clue,
            String orientation,
            int hIndex,
            int wIndex
    ) {
        return new PlacedWordResult(
                text,
                identifier,
                clue,
                orientation,
                new PlacedWordResult.Coordinates(hIndex, wIndex)
        );
    }
}
