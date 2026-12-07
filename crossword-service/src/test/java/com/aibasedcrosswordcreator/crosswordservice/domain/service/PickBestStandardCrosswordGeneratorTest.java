package com.aibasedcrosswordcreator.crosswordservice.domain.service;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PickBestStandardCrosswordGeneratorTest {

    @Mock
    private CrosswordGenerator generator;

    @InjectMocks
    private PickBestStandardCrosswordGenerator pickBestGenerator;

    private static final int WIDTH = 7;
    private static final int HEIGHT = 5;

    private static final IdentifierDisplayMode DISPLAY_MODE =
            IdentifierDisplayMode.OUTSIDE_GRID;

    @Test
    @DisplayName("Should select crossword with most words")
    void shouldSelectCrosswordWithMostWords() {
        var pairs = List.of(
                new WordCluePair("cat", "Cat clue"),
                new WordCluePair("abcde", "First clue"),
                new WordCluePair("cch", "Second clue")
        );

        var words = pairs.stream()
                .map(WordCluePair::word)
                .toList();

        var first = createSingleWordDraft("cat");
        var second = createTwoWordDraft();

        when(generator.generateCrossword(words, HEIGHT, WIDTH, DISPLAY_MODE))
                .thenReturn(first, second);

        var result = pickBestGenerator.generate(
                pairs, "Animals", "en", WIDTH, HEIGHT, 1, DISPLAY_MODE
        );

        assertThat(result.words()).hasSize(2);
        assertThat(result.words())
                .extracting(StandardCrossword.PlacedWord::text)
                .containsExactlyInAnyOrder("abcde", "cch");

        verify(generator, times(2))
                .generateCrossword(words, HEIGHT, WIDTH, DISPLAY_MODE);
    }

    @Test
    @DisplayName("Should prefer crossword touching all edges when word count is equal")
    void shouldPreferCrosswordTouchingAllEdgesWhenWordCountIsEqual() {
        var pairs = List.of(
                new WordCluePair("abcde", "First clue"),
                new WordCluePair("cch", "Second clue"),
                new WordCluePair("abcdefg", "Third clue"),
                new WordCluePair("aacbb", "Fourth clue")
        );

        var words = pairs.stream()
                .map(WordCluePair::word)
                .toList();

        var first = createTwoWordDraft();
        var second = createDraftTouchingAllEdges();

        when(generator.generateCrossword(words, HEIGHT, WIDTH, DISPLAY_MODE))
                .thenReturn(first, second);

        var result = pickBestGenerator.generate(
                pairs, "Test", "en", WIDTH, HEIGHT, 1, DISPLAY_MODE
        );

        assertThat(result.words()).hasSize(2);
        assertThat(result.words())
                .extracting(StandardCrossword.PlacedWord::text)
                .containsExactlyInAnyOrder("abcdefg", "aacbb");

        verify(generator, times(2))
                .generateCrossword(words, HEIGHT, WIDTH, DISPLAY_MODE);
    }

    @Test
    @DisplayName("Should keep current crossword when both candidates have the same quality")
    void shouldKeepCurrentCrosswordWhenBothCandidatesHaveSameQuality() {
        var pairs = List.of(
                new WordCluePair("abcdefg", "First clue"),
                new WordCluePair("aacbb", "Second clue")
        );

        var words = pairs.stream()
                .map(WordCluePair::word)
                .toList();

        var first = createDraftTouchingAllEdges();
        var second = createDraftTouchingAllEdges();

        when(generator.generateCrossword(words, HEIGHT, WIDTH, DISPLAY_MODE))
                .thenReturn(first, second);

        var result = pickBestGenerator.generate(
                pairs, "Test", "en", WIDTH, HEIGHT, 1, DISPLAY_MODE
        );

        assertThat(result.words()).hasSize(2);
        assertThat(result.words())
                .extracting(StandardCrossword.PlacedWord::clue)
                .containsExactlyInAnyOrder("First clue", "Second clue");

        verify(generator, times(2))
                .generateCrossword(words, HEIGHT, WIDTH, DISPLAY_MODE);
    }

    @Test
    @DisplayName("Should generate crossword once when iterations is zero")
    void shouldGenerateCrosswordOnceWhenIterationsIsZero() {
        var pairs = List.of(
                new WordCluePair("cat", "Cat clue")
        );

        var words = pairs.stream()
                .map(WordCluePair::word)
                .toList();

        var draft = createSingleWordDraft("cat");

        when(generator.generateCrossword(words, HEIGHT, WIDTH, DISPLAY_MODE))
                .thenReturn(draft);

        var result = pickBestGenerator.generate(
                pairs, "Animals", "en", WIDTH, HEIGHT, 0, DISPLAY_MODE
        );

        assertThat(result.words()).hasSize(1);
        assertThat(result.words().iterator().next().text()).isEqualTo("cat");

        verify(generator, times(1))
                .generateCrossword(words, HEIGHT, WIDTH, DISPLAY_MODE);
    }

    private CrosswordDraft createSingleWordDraft(String word) {
        var draft = new CrosswordDraft(HEIGHT, WIDTH, DISPLAY_MODE);

        draft.placeWord(
                word,
                "1",
                WordOrientation.HORIZONTAL,
                new Point(2, 0)
        );

        return draft;
    }

    private CrosswordDraft createTwoWordDraft() {
        var draft = new CrosswordDraft(HEIGHT, WIDTH, DISPLAY_MODE);

        draft.placeWord(
                "abcde",
                "1",
                WordOrientation.HORIZONTAL,
                new Point(2, 0)
        );

        draft.placeWord(
                "cch",
                "2",
                WordOrientation.VERTICAL,
                new Point(1, 2)
        );

        return draft;
    }

    private CrosswordDraft createDraftTouchingAllEdges() {
        var draft = new CrosswordDraft(HEIGHT, WIDTH, DISPLAY_MODE);

        draft.placeWord(
                "abcdefg",
                "1",
                WordOrientation.HORIZONTAL,
                new Point(2, 0)
        );

        draft.placeWord(
                "aacbb",
                "2",
                WordOrientation.VERTICAL,
                new Point(0, 2)
        );

        return draft;
    }
}
