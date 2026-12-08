package com.aibasedcrosswordcreator.crosswordservice.application.service;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordsResult;
import com.aibasedcrosswordcreator.crosswordservice.application.model.WordCluePairResult;
import com.aibasedcrosswordcreator.crosswordservice.application.port.CurrentUserIdRetriever;
import com.aibasedcrosswordcreator.crosswordservice.application.port.StandardCrosswordFetcher;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateStandardCrosswordCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateWordsCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GetStandardCrosswordCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GetStandardCrosswordsCommand;
import com.aibasedcrosswordcreator.crosswordservice.domain.exception.CrosswordNotFoundException;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.*;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.StandardCrosswordRepository;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.StandardCrosswordSaver;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.WordClueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StandardCrosswordServiceTest {

    private static final int ITERATIONS = 2;
    private static final int WIDTH = 5;
    private static final int HEIGHT = 5;
    private static final int REQUIRED_PAIRS = 13;

    @Mock
    private StandardCrosswordRepository standardCrosswordRepository;

    @Mock
    private WordService wordService;

    @Mock
    private StandardCrosswordSaver standardCrosswordSaver;

    @Mock
    private CurrentUserIdRetriever currentUserIdRetriever;

    @Mock
    private WordClueRepository wordClueRepository;

    @Mock
    private StandardCrosswordFetcher standardCrosswordFetcher;

    @Mock
    private CrosswordGenerator standardCrosswordGenerator;

    private StandardCrosswordService service;

    @BeforeEach
    void setUp() {
        service = new StandardCrosswordService(
                wordService,
                ITERATIONS,
                standardCrosswordRepository,
                standardCrosswordSaver,
                currentUserIdRetriever,
                wordClueRepository,
                standardCrosswordFetcher,
                standardCrosswordGenerator
        );
    }

    @Test
    @DisplayName("Should fetch crosswords")
    void shouldFetchCrosswords() {
        var command = new GetStandardCrosswordsCommand(
                10, 0, null, null, null, null, null, null, null
        );
        var expected = new GetStandardCrosswordsResult(1, 0, 0, List.of());

        when(standardCrosswordFetcher.fetch(command)).thenReturn(expected);

        var result = service.getCrosswords(command);

        assertThat(result).isSameAs(expected);
        verify(standardCrosswordFetcher).fetch(command);
    }

    @Test
    @DisplayName("Should generate crossword without AI")
    void shouldGenerateWithoutAi() {
        stubCrosswordGeneration();

        var command = createCommand(null, null);
        var pairs = List.of(
                new WordCluePair("kot", "Zwierzę domowe")
        );

        when(wordClueRepository.findAll("theme", "pl", WIDTH))
                .thenReturn(pairs);

        var result = service.generateWithoutAi(command);

        assertThat(result).isNotNull();
        assertThat(result.theme()).isEqualTo("theme");
        assertThat(result.language()).isEqualTo("pl");
        assertThat(result.creator()).isEqualTo("creator");

        verify(wordClueRepository).findAll("theme", "pl", WIDTH);
        verify(standardCrosswordGenerator, times(ITERATIONS + 1))
                .generateCrossword(
                        List.of("kot"),
                        HEIGHT,
                        WIDTH,
                        IdentifierDisplayMode.OUTSIDE_GRID
                );
        verify(standardCrosswordSaver).save(any(StandardCrossword.class));
        verifyNoInteractions(wordService);
    }

    @Test
    @DisplayName("Should throw exception when no word clue pairs are available without AI")
    void shouldThrowExceptionWhenNoPairsWithoutAi() {
        var command = createCommand(null, null);

        when(wordClueRepository.findAll("theme", "pl", WIDTH))
                .thenReturn(List.of());

        assertThatThrownBy(() -> service.generateWithoutAi(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Words not found for theme theme");

        verifyNoInteractions(standardCrosswordGenerator, standardCrosswordSaver);
    }

    @Test
    @DisplayName("Should generate additional pairs with AI when below the threshold")
    void shouldGenerateAdditionalPairsBelowThreshold() {
        stubCrosswordGeneration();

        var command = createCommand("provider", "model");
        var pairs = createPairs(REQUIRED_PAIRS - 1);

        when(wordClueRepository.findAll(
                "theme", "pl", "provider", "model", WIDTH
        )).thenReturn(pairs);

        when(wordService.generateWordCluePairs(any(GenerateWordsCommand.class)))
                .thenReturn(List.of(
                        new WordCluePairResult(
                                "pies",
                                "Najlepszy przyjaciel człowieka"
                        )
                ));

        var result = service.generateWithAi(command);

        assertThat(result).isNotNull();

        verify(wordService).generateWordCluePairs(
                new GenerateWordsCommand(
                        "provider",
                        "model",
                        new GenerateWordsCommand.Details(
                                "theme",
                                "pl",
                                WIDTH * HEIGHT,
                                WIDTH
                        )
                )
        );

        verify(standardCrosswordSaver).save(argThat(crossword ->
                "provider".equals(crossword.provider())
                        && "model".equals(crossword.model())
                        && "creator".equals(crossword.creator())
        ));
    }

    @ParameterizedTest
    @ValueSource(ints = {REQUIRED_PAIRS, REQUIRED_PAIRS + 1})
    @DisplayName("Should not generate additional pairs with AI when threshold is reached")
    void shouldNotGenerateAdditionalPairsWhenThresholdIsReached(int pairsCount) {
        stubCrosswordGeneration();

        var command = createCommand("provider", "model");

        when(wordClueRepository.findAll(
                "theme", "pl", "provider", "model", WIDTH
        )).thenReturn(createPairs(pairsCount));

        var result = service.generateWithAi(command);

        assertThat(result).isNotNull();

        verifyNoInteractions(wordService);
        verify(standardCrosswordSaver).save(any(StandardCrossword.class));
    }

    @Test
    @DisplayName("Should use AI generation when provider is specified")
    void shouldUseAiWhenProviderIsSpecified() {
        stubCrosswordGeneration();

        var command = createCommand("provider", null);

        when(wordClueRepository.findAll(
                "theme", "pl", "provider", null, WIDTH
        )).thenReturn(createPairs(REQUIRED_PAIRS));

        var result = service.generateCrossword(command);

        assertThat(result).isNotNull();

        verify(wordClueRepository).findAll(
                "theme", "pl", "provider", null, WIDTH
        );
        verify(wordClueRepository, never()).findAll("theme", "pl", WIDTH);
    }

    @Test
    @DisplayName("Should use AI generation when model is specified")
    void shouldUseAiWhenModelIsSpecified() {
        stubCrosswordGeneration();

        var command = createCommand(null, "model");

        when(wordClueRepository.findAll(
                "theme", "pl", null, "model", WIDTH
        )).thenReturn(createPairs(REQUIRED_PAIRS));

        var result = service.generateCrossword(command);

        assertThat(result).isNotNull();

        verify(wordClueRepository).findAll(
                "theme", "pl", null, "model", WIDTH
        );
        verify(wordClueRepository, never()).findAll("theme", "pl", WIDTH);
    }

    @Test
    @DisplayName("Should use generation without AI when provider and model are null")
    void shouldUseGenerationWithoutAiWhenProviderAndModelAreNull() {
        stubCrosswordGeneration();

        var command = createCommand(null, null);

        when(wordClueRepository.findAll("theme", "pl", WIDTH))
                .thenReturn(List.of(
                        new WordCluePair("kot", "Zwierzę domowe")
                ));

        var result = service.generateCrossword(command);

        assertThat(result).isNotNull();

        verify(wordClueRepository).findAll("theme", "pl", WIDTH);
        verify(wordClueRepository, never()).findAll(
                eq("theme"), eq("pl"), any(), any(), any()
        );
        verifyNoInteractions(wordService);
    }

    @Test
    @DisplayName("Should return crossword by ID")
    void shouldReturnCrosswordById() {
        var command = new GetStandardCrosswordCommand("crossword-id");
        var crossword = new StandardCrossword(
                new CrosswordId("crossword-id"),
                WIDTH,
                HEIGHT,
                "creator",
                "theme",
                "pl",
                null,
                null,
                Set.of(),
                IdentifierDisplayMode.OUTSIDE_GRID,
                Instant.now()
        );

        when(standardCrosswordRepository.findById(
                new CrosswordId("crossword-id")
        )).thenReturn(Optional.of(crossword));

        var result = service.getCrosswordById(command);

        assertThat(result.id()).isEqualTo("crossword-id");
        assertThat(result.theme()).isEqualTo("theme");
        assertThat(result.creator()).isEqualTo("creator");

        verify(standardCrosswordRepository).findById(
                new CrosswordId("crossword-id")
        );
    }

    @Test
    @DisplayName("Should throw CrosswordNotFoundException when crossword does not exist")
    void shouldThrowExceptionWhenCrosswordDoesNotExist() {
        var command = new GetStandardCrosswordCommand("missing-id");

        when(standardCrosswordRepository.findById(
                new CrosswordId("missing-id")
        )).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getCrosswordById(command))
                .isInstanceOf(CrosswordNotFoundException.class)
                .hasMessage("Crossword not found: missing-id");
    }

    private void stubCrosswordGeneration() {
        when(currentUserIdRetriever.retrieve())
                .thenReturn(Optional.of("creator"));

        when(standardCrosswordSaver.save(any(StandardCrossword.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(standardCrosswordGenerator.generateCrossword(
                anyList(),
                anyInt(),
                anyInt(),
                any(IdentifierDisplayMode.class)
        )).thenReturn(createDraft());
    }

    private GenerateStandardCrosswordCommand createCommand(
            String provider,
            String model
    ) {
        return new GenerateStandardCrosswordCommand(
                "theme",
                HEIGHT,
                WIDTH,
                provider,
                model,
                "pl",
                IdentifierDisplayMode.OUTSIDE_GRID
        );
    }

    private List<WordCluePair> createPairs(int count) {
        var pairs = new ArrayList<WordCluePair>();

        pairs.add(new WordCluePair("kot", "Zwierzę domowe"));

        for (int i = 1; i < count; i++) {
            pairs.add(new WordCluePair("word" + i, "clue" + i));
        }

        return pairs;
    }

    private CrosswordDraft createDraft() {
        var draft = new CrosswordDraft(
                HEIGHT,
                WIDTH,
                IdentifierDisplayMode.OUTSIDE_GRID
        );

        draft.placeWord(
                "kot",
                "1",
                WordOrientation.HORIZONTAL,
                new Point(1, 1)
        );

        return draft;
    }
}
