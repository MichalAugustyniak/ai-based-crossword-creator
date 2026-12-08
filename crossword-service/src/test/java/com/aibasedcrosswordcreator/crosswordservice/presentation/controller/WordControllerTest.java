package com.aibasedcrosswordcreator.crosswordservice.presentation.controller;

import com.aibasedcrosswordcreator.crosswordservice.application.model.WordCluePairResult;
import com.aibasedcrosswordcreator.crosswordservice.application.service.WordService;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateWordsCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.SaveWordsAndGenerateCluesCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.SaveWordsWithCluesCommand;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.security.JwtConverterProperties;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.security.SecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WordController.class)
@ActiveProfiles("test")
@Import({
        SecurityConfig.class,
        WordControllerTest.TestConfig.class
})
class WordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WordService service;

    @TestConfiguration
    @EnableConfigurationProperties(JwtConverterProperties.class)
    static class TestConfig {
    }

    @Test
    @WithMockUser(roles = "admin")
    @DisplayName("Should generate words and return CREATED with generated words and clues")
    void shouldGenerateWords() throws Exception {
        var request = """
                {
                    "provider": "openai",
                    "model": "gpt-4",
                    "details": {
                        "theme": "animals",
                        "language": "English",
                        "quantity": 2,
                        "maxLength": 10
                    }
                }
                """;

        var generatedWords = List.of(
                new WordCluePairResult("cat", "A small domesticated feline"),
                new WordCluePairResult("dog", "A common domesticated animal")
        );

        when(service.generateWordCluePairs(
                new GenerateWordsCommand(
                        "openai",
                        "gpt-4",
                        new GenerateWordsCommand.Details(
                                "animals", "English", 2, 10
                        )
                )
        )).thenReturn(generatedWords);

        mockMvc.perform(post("/api/words/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.words.length()").value(2))
                .andExpect(jsonPath("$.words[0].word").value("cat"))
                .andExpect(jsonPath("$.words[0].clue")
                        .value("A small domesticated feline"))
                .andExpect(jsonPath("$.words[1].word").value("dog"))
                .andExpect(jsonPath("$.words[1].clue")
                        .value("A common domesticated animal"));

        verify(service).generateWordCluePairs(
                new GenerateWordsCommand(
                        "openai",
                        "gpt-4",
                        new GenerateWordsCommand.Details(
                                "animals", "English", 2, 10
                        )
                )
        );
    }

    @Test
    @WithMockUser(roles = "admin")
    @DisplayName("Should save words with clues and return OK")
    void shouldSaveWordsWithClues() throws Exception {
        var request = """
                {
                    "theme": "animals",
                    "language": "English",
                    "provider": "openai",
                    "model": "gpt-4",
                    "wordsAndClues": [
                        {
                            "word": "cat",
                            "clue": "A small domesticated feline"
                        },
                        {
                            "word": "dog",
                            "clue": "A common domesticated animal"
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/words/save-with-clues")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk());

        verify(service).saveWordsWithClues(
                new SaveWordsWithCluesCommand(
                        "animals",
                        "English",
                        "openai",
                        "gpt-4",
                        List.of(
                                new WordCluePairResult(
                                        "cat", "A small domesticated feline"
                                ),
                                new WordCluePairResult(
                                        "dog", "A common domesticated animal"
                                )
                        )
                )
        );
    }

    @Test
    @WithMockUser(roles = "admin")
    @DisplayName("Should save words, generate clues and return OK")
    void shouldSaveWordsAndGenerateClues() throws Exception {
        var request = """
                {
                    "language": "English",
                    "theme": "animals",
                    "provider": "openai",
                    "model": "gpt-4",
                    "words": ["cat", "dog"]
                }
                """;

        mockMvc.perform(post("/api/words/save-and-generate-clues")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk());

        verify(service).saveWordsAndGenerateClues(
                new SaveWordsAndGenerateCluesCommand(
                        "English",
                        "animals",
                        "openai",
                        "gpt-4",
                        List.of("cat", "dog")
                )
        );
    }

    @Test
    @WithMockUser(roles = "admin")
    @DisplayName("Should return BAD_REQUEST when request contains malformed JSON")
    void shouldReturnBadRequestForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/words/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "provider": "openai",
                                    "model":
                                """))
                .andExpect(status().isBadRequest());
    }
}