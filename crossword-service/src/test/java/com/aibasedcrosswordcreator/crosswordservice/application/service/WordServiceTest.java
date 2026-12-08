package com.aibasedcrosswordcreator.crosswordservice.application.service;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GeneratedCluesResponse;
import com.aibasedcrosswordcreator.crosswordservice.application.model.GeneratedWordsResponse;
import com.aibasedcrosswordcreator.crosswordservice.application.model.WordCluePairResult;
import com.aibasedcrosswordcreator.crosswordservice.application.port.PromptSender;
import com.aibasedcrosswordcreator.crosswordservice.application.port.model.Prompt;
import com.aibasedcrosswordcreator.crosswordservice.application.port.model.PromptDetails;
import com.aibasedcrosswordcreator.crosswordservice.application.port.model.PromptResponse;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateCluesCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateWordsCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.SaveWordsAndGenerateCluesCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.SaveWordsWithCluesCommand;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.WordClueRepository;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.model.WordWithClue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WordServiceTest {

    @Mock
    private WordPromptBuilder wordPromptBuilder;

    @Mock
    private PromptSender promptSender;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private WordClueRepository wordClueRepository;

    @InjectMocks
    private WordService wordService;

    @Test
    @DisplayName("Should generate clues for new words")
    void shouldGenerateCluesForNewWords() {
        var command = new GenerateWordsCommand(
                "OpenAI",
                "gpt-4",
                new GenerateWordsCommand.Details("Animals", "English", 2, 10)
        );

        var wordsPrompt = new Prompt("Generate words", GeneratedWordsResponse.class);
        var cluesPrompt = new Prompt("Generate clues", GeneratedCluesResponse.class);

        when(wordPromptBuilder.generateWords(command.details()))
                .thenReturn(wordsPrompt);

        when(promptSender.send(eq(wordsPrompt), any(PromptDetails.class)))
                .thenReturn(new PromptResponse("words-json"));

        when(objectMapper.readValue("words-json", GeneratedWordsResponse.class))
                .thenReturn(new GeneratedWordsResponse(List.of("cat", "dog")));

        when(wordClueRepository.findWordsWithClues(
                List.of("cat", "dog"), "Animals", "English", "OpenAI", "gpt-4"
        )).thenReturn(List.of());

        when(wordPromptBuilder.generateClues(any(GenerateCluesCommand.class)))
                .thenReturn(cluesPrompt);

        when(promptSender.send(eq(cluesPrompt), any(PromptDetails.class)))
                .thenReturn(new PromptResponse("clues-json"));

        when(objectMapper.readValue("clues-json", GeneratedCluesResponse.class))
                .thenReturn(new GeneratedCluesResponse(List.of("A small feline", "A domestic canine")));

        var result = wordService.generateWordCluePairs(command);

        assertEquals(2, result.size());
        assertEquals(new WordCluePairResult("cat", "A small feline"), result.get(0));
        assertEquals(new WordCluePairResult("dog", "A domestic canine"), result.get(1));

        verify(wordClueRepository).saveAllWordsWithClues(
                List.of(
                        new WordWithClue("cat", "A small feline"),
                        new WordWithClue("dog", "A domestic canine")
                ),
                "Animals", "English", "OpenAI", "gpt-4"
        );
    }

    @Test
    @DisplayName("Should reuse existing clues and generate missing ones")
    void shouldReuseExistingCluesAndGenerateMissingOnes() {
        var command = new GenerateWordsCommand(
                "OpenAI",
                "gpt-4",
                new GenerateWordsCommand.Details("Animals", "English", 2, 10)
        );

        var wordsPrompt = new Prompt("Generate words", GeneratedWordsResponse.class);
        var cluesPrompt = new Prompt("Generate clues", GeneratedCluesResponse.class);

        when(wordPromptBuilder.generateWords(command.details()))
                .thenReturn(wordsPrompt);

        when(promptSender.send(eq(wordsPrompt), any(PromptDetails.class)))
                .thenReturn(new PromptResponse("words-json"));

        when(objectMapper.readValue("words-json", GeneratedWordsResponse.class))
                .thenReturn(new GeneratedWordsResponse(List.of("cat", "dog")));

        when(wordClueRepository.findWordsWithClues(
                List.of("cat", "dog"), "Animals", "English", "OpenAI", "gpt-4"
        )).thenReturn(List.of(
                new WordWithClue("cat", "Existing cat clue")
        ));

        when(wordPromptBuilder.generateClues(any(GenerateCluesCommand.class)))
                .thenReturn(cluesPrompt);

        when(promptSender.send(eq(cluesPrompt), any(PromptDetails.class)))
                .thenReturn(new PromptResponse("clues-json"));

        when(objectMapper.readValue("clues-json", GeneratedCluesResponse.class))
                .thenReturn(new GeneratedCluesResponse(List.of("New dog clue")));

        var result = wordService.generateWordCluePairs(command);

        assertEquals(1, result.size());
        assertEquals(new WordCluePairResult("dog", "New dog clue"), result.getFirst());

        verify(wordPromptBuilder).generateClues(
                new GenerateCluesCommand(List.of("dog"), "Animals", "English")
        );

        verify(wordClueRepository).saveAllWordsWithClues(
                List.of(new WordWithClue("dog", "New dog clue")),
                "Animals", "English", "OpenAI", "gpt-4"
        );
    }

    @Test
    @DisplayName("Should request missing clues in another batch")
    void shouldRequestMissingCluesInAnotherBatch() {
        var command = new GenerateWordsCommand(
                "OpenAI",
                "gpt-4",
                new GenerateWordsCommand.Details("Animals", "English", 3, 10)
        );

        var wordsPrompt = new Prompt("Generate words", GeneratedWordsResponse.class);
        var cluesPrompt = new Prompt("Generate clues", GeneratedCluesResponse.class);

        when(wordPromptBuilder.generateWords(command.details()))
                .thenReturn(wordsPrompt);

        when(promptSender.send(eq(wordsPrompt), any(PromptDetails.class)))
                .thenReturn(new PromptResponse("words-json"));

        when(objectMapper.readValue("words-json", GeneratedWordsResponse.class))
                .thenReturn(new GeneratedWordsResponse(List.of("cat", "dog", "bird")));

        when(wordClueRepository.findWordsWithClues(
                anyList(), eq("Animals"), eq("English"), eq("OpenAI"), eq("gpt-4")
        )).thenReturn(List.of());

        when(wordPromptBuilder.generateClues(any(GenerateCluesCommand.class)))
                .thenReturn(cluesPrompt);

        when(promptSender.send(eq(cluesPrompt), any(PromptDetails.class)))
                .thenReturn(
                        new PromptResponse("first-clues-json"),
                        new PromptResponse("second-clues-json")
                );

        when(objectMapper.readValue("first-clues-json", GeneratedCluesResponse.class))
                .thenReturn(new GeneratedCluesResponse(List.of("Cat clue", "Dog clue")));

        when(objectMapper.readValue("second-clues-json", GeneratedCluesResponse.class))
                .thenReturn(new GeneratedCluesResponse(List.of("Bird clue")));

        var result = wordService.generateWordCluePairs(command);

        assertEquals(3, result.size());
        assertEquals("Cat clue", result.get(0).clue());
        assertEquals("Dog clue", result.get(1).clue());
        assertEquals("Bird clue", result.get(2).clue());

        verify(wordPromptBuilder, times(2))
                .generateClues(any(GenerateCluesCommand.class));

        verify(wordPromptBuilder).generateClues(
                new GenerateCluesCommand(
                        List.of("cat", "dog", "bird"), "Animals", "English"
                )
        );

        verify(wordPromptBuilder).generateClues(
                new GenerateCluesCommand(
                        List.of("bird"), "Animals", "English"
                )
        );
    }

    @Test
    @DisplayName("Should not save clues when AI returns empty list ")
    void shouldNotSaveCluesWhenAiReturnsEmptyList() {
        var command = new GenerateWordsCommand(
                "OpenAI",
                "gpt-4",
                new GenerateWordsCommand.Details("Animals", "English", 1, 10)
        );

        var wordsPrompt = new Prompt("Generate words", GeneratedWordsResponse.class);
        var cluesPrompt = new Prompt("Generate clues", GeneratedCluesResponse.class);

        when(wordPromptBuilder.generateWords(command.details()))
                .thenReturn(wordsPrompt);

        when(promptSender.send(eq(wordsPrompt), any(PromptDetails.class)))
                .thenReturn(new PromptResponse("words-json"));

        when(objectMapper.readValue("words-json", GeneratedWordsResponse.class))
                .thenReturn(new GeneratedWordsResponse(List.of("cat")));

        when(wordClueRepository.findWordsWithClues(
                anyList(), eq("Animals"), eq("English"), eq("OpenAI"), eq("gpt-4")
        )).thenReturn(List.of());

        when(wordPromptBuilder.generateClues(any(GenerateCluesCommand.class)))
                .thenReturn(cluesPrompt);

        when(promptSender.send(eq(cluesPrompt), any(PromptDetails.class)))
                .thenReturn(new PromptResponse("empty-clues-json"));

        when(objectMapper.readValue("empty-clues-json", GeneratedCluesResponse.class))
                .thenReturn(new GeneratedCluesResponse(List.of()));

        var result = wordService.generateWordCluePairs(command);

        assertTrue(result.isEmpty());

        verify(wordClueRepository).saveAllWordsWithClues(
                List.of(new WordWithClue("cat", null)),
                "Animals", "English", "OpenAI", "gpt-4"
        );

        verify(promptSender, times(2))
                .send(any(Prompt.class), any(PromptDetails.class));
    }

    @Test
    @DisplayName("Should throw exception when generated words are null")
    void shouldThrowExceptionWhenGeneratedWordsAreNull() {
        var command = new GenerateWordsCommand(
                "OpenAI",
                "gpt-4",
                new GenerateWordsCommand.Details("Animals", "English", 2, 10)
        );

        var wordsPrompt = new Prompt("Generate words", GeneratedWordsResponse.class);

        when(wordPromptBuilder.generateWords(command.details()))
                .thenReturn(wordsPrompt);

        when(promptSender.send(eq(wordsPrompt), any(PromptDetails.class)))
                .thenReturn(new PromptResponse("words-json"));

        when(objectMapper.readValue("words-json", GeneratedWordsResponse.class))
                .thenReturn(new GeneratedWordsResponse(null));

        assertThrows(
                IllegalStateException.class,
                () -> wordService.generateWordCluePairs(command)
        );

        verifyNoInteractions(wordClueRepository);
    }

    @Test
    @DisplayName("Should generate and save clues for provided words")
    void shouldGenerateAndSaveCluesForProvidedWords() {
        var command = new SaveWordsAndGenerateCluesCommand(
                "English",
                "Animals",
                "OpenAI",
                "gpt-4",
                List.of("cat", "dog")
        );

        var cluesPrompt = new Prompt("Generate clues", GeneratedCluesResponse.class);

        when(wordPromptBuilder.generateClues(any(GenerateCluesCommand.class)))
                .thenReturn(cluesPrompt);

        when(promptSender.send(eq(cluesPrompt), any(PromptDetails.class)))
                .thenReturn(new PromptResponse("clues-json"));

        when(objectMapper.readValue("clues-json", GeneratedCluesResponse.class))
                .thenReturn(new GeneratedCluesResponse(
                        List.of("Cat clue", "Dog clue")
                ));

        wordService.saveWordsAndGenerateClues(command);

        verify(wordClueRepository).saveAllWordsWithClues(
                List.of(
                        new WordWithClue("cat", "Cat clue"),
                        new WordWithClue("dog", "Dog clue")
                ),
                "Animals", "English", "OpenAI", "gpt-4"
        );
    }

    @Test
    @DisplayName("Should not generate clues for empty word list")
    void shouldNotGenerateCluesForEmptyWordList() {
        var command = new SaveWordsAndGenerateCluesCommand(
                "English",
                "Animals",
                "OpenAI",
                "gpt-4",
                List.of()
        );

        wordService.saveWordsAndGenerateClues(command);

        verifyNoInteractions(wordPromptBuilder);
        verifyNoInteractions(promptSender);
        verifyNoInteractions(objectMapper);

        verify(wordClueRepository).saveAllWordsWithClues(
                List.of(), "Animals", "English", "OpenAI", "gpt-4"
        );
    }

    @Test
    @DisplayName("Should save words with provided clues")
    void shouldSaveWordsWithProvidedClues() {
        var command = new SaveWordsWithCluesCommand(
                "Animals",
                "English",
                "OpenAI",
                "gpt-4",
                List.of(
                        new WordCluePairResult("CAT", "Cat clue"),
                        new WordCluePairResult("DOG", "Dog clue")
                )
        );

        wordService.saveWordsWithClues(command);

        verify(wordClueRepository).saveAllWordsWithClues(
                List.of(
                        new WordWithClue("cat", "Cat clue"),
                        new WordWithClue("dog", "Dog clue")
                ),
                "Animals", "English", "OpenAI", "gpt-4"
        );

        verifyNoInteractions(wordPromptBuilder);
        verifyNoInteractions(promptSender);
        verifyNoInteractions(objectMapper);
    }
}
