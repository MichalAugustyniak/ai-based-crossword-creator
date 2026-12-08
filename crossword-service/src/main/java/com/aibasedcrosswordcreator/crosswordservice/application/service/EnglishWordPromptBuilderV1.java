package com.aibasedcrosswordcreator.crosswordservice.application.service;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GeneratedCluesResponse;
import com.aibasedcrosswordcreator.crosswordservice.application.model.GeneratedWordsResponse;
import com.aibasedcrosswordcreator.crosswordservice.application.model.GeneratedWordsWithCluesResponse;
import com.aibasedcrosswordcreator.crosswordservice.application.port.model.Prompt;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateCluesCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateWordsCommand;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Validated
@Component
public class EnglishWordPromptBuilderV1 implements WordPromptBuilder {

    @Override
    public Prompt generateWords(
            @NotNull GenerateWordsCommand.Details command
    ) {
        String prompt = """
                Generate %d words (or as many as possible).
                Language: %s.
                Maximum word length: %d.
                Theme: %s.

                Return only valid JSON in the following format:
                {
                  "words": ["word1", "word2"]
                }
                """.formatted(
                command.quantity(),
                command.language(),
                command.maxLength(),
                command.theme()
        );

        return new Prompt(
                prompt,
                GeneratedWordsResponse.class
        );
    }

    @Override
    public Prompt generateClues(
            @NotNull GenerateCluesCommand command
    ) {
        String prompt = """
                Generate a short description for each given word.

                Language: %s.
                Theme: %s.

                Requirements:
                - Do not repeat the given words.
                - Preserve the order of the words.
                - Generate exactly one clue for each word.

                Words: %s

                Return only valid JSON in the following format:
                {
                  "clues": ["clue1", "clue2"]
                }
                """.formatted(
                command.language(),
                command.theme(),
                command.words()
        );

        return new Prompt(
                prompt,
                GeneratedCluesResponse.class
        );
    }

    @Override
    public Prompt generateWordsWithClues(
            @NotNull GenerateWordsCommand.Details command
    ) {
        String prompt = """
                Generate %d words and their descriptions.

                Theme: %s.
                Language: %s.
                Maximum word length: %d.

                Requirements:
                - Descriptions must fit the given theme and language.
                - Generate exactly %d word-clue pairs.

                Return only valid JSON in the following format:
                {
                  "words": [
                    {
                      "word": "example",
                      "clue": "example description"
                    }
                  ]
                }
                """.formatted(
                command.quantity(),
                command.theme(),
                command.language(),
                command.maxLength(),
                command.quantity()
        );

        return new Prompt(
                prompt,
                GeneratedWordsWithCluesResponse.class
        );
    }
}
