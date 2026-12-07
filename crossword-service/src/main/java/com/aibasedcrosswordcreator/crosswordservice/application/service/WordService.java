package com.aibasedcrosswordcreator.crosswordservice.application.service;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GeneratedCluesResponse;
import com.aibasedcrosswordcreator.crosswordservice.application.model.GeneratedWordsResponse;
import com.aibasedcrosswordcreator.crosswordservice.application.model.WordCluePairResult;
import com.aibasedcrosswordcreator.crosswordservice.application.port.PromptSender;
import com.aibasedcrosswordcreator.crosswordservice.application.port.model.PromptDetails;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateCluesCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateWordsCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.SaveWordsAndGenerateCluesCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.SaveWordsWithCluesCommand;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.WordClueRepository;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.model.WordWithClue;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import tools.jackson.databind.ObjectMapper;

import java.util.*;

@Service
@Validated
public class WordService {
    private final WordPromptBuilder wordPromptBuilder;
    private final PromptSender promptSender;
    private final ObjectMapper objectMapper;
    private final WordClueRepository wordClueRepository;

    public WordService(
            WordPromptBuilder wordPromptBuilder,
            PromptSender promptSender, ObjectMapper objectMapper,
            WordClueRepository wordClueRepository
    ) {
        this.wordPromptBuilder = wordPromptBuilder;
        this.promptSender = promptSender;
        this.objectMapper = objectMapper;
        this.wordClueRepository = wordClueRepository;
    }

    public List<WordCluePairResult> generateWordCluePairs(@Valid @NotNull GenerateWordsCommand command) {
        var theme = command.details().theme();
        var language = command.details().language();
        var provider = command.provider();
        var model = command.model();

        var prompt = wordPromptBuilder.generateWords(command.details());
        var details = new PromptDetails(provider, model);
        var response = promptSender.send(prompt, details).text();

        var generatedWords = (GeneratedWordsResponse) objectMapper.readValue(response, prompt.responseType());
        List<String> words = generatedWords.words();
        if (words == null) {
            throw new IllegalStateException(
                    "Something went wrong while generating words"
            );
        }

        var wordsWithClues = wordClueRepository.findWordsWithClues(words, theme, language, provider, model);
        var wordStringWordWithClueMap = new HashMap<String, WordWithClue>();
        wordsWithClues.forEach(wordWithClue ->
                wordStringWordWithClueMap.put(wordWithClue.word(), wordWithClue));
        var wordsWithoutClues = new LinkedList<String>();
        for (var word : words) {
            var wordWithClue = wordStringWordWithClueMap.get(word);
            if (wordWithClue == null || wordWithClue.clue() == null) {
                wordsWithoutClues.add(word);
            }
        }
        var clues = new ArrayList<>(fetchClues(wordsWithoutClues, theme, language, provider, model));

        var newWordsWithClues = new LinkedList<WordWithClue>();
        int index = 0;
        for (var wordWithoutClue : wordsWithoutClues) {
            var newWordWithClue = new WordWithClue(wordWithoutClue, index < clues.size() ? clues.get(index++) : null);
            newWordsWithClues.add(newWordWithClue);
        }

        wordClueRepository.saveAllWordsWithClues(newWordsWithClues, theme, language, provider, model);

        return newWordsWithClues.stream()
                .filter(wordWithClue -> wordWithClue.clue() != null)
                .map(wordWithClue -> new WordCluePairResult(wordWithClue.word(), wordWithClue.clue()))
                .toList();
    }

    public void saveWordsAndGenerateClues(@Valid @NotNull SaveWordsAndGenerateCluesCommand command) {
        var words = new ArrayList<>(command.words());
        var theme = command.theme();
        var language = command.language();
        var provider = command.provider();
        var model = command.model();
        var wordsWithClues = new LinkedList<WordWithClue>();
        var clues = fetchClues(words, theme, language, provider, model);
        for (int i = 0; i < words.size(); i++) {
            wordsWithClues.add(new WordWithClue(words.get(i), clues.get(i)));
        }
        wordClueRepository.saveAllWordsWithClues(wordsWithClues, theme, language, provider, model);
    }

    public void saveWordsWithClues(@Valid @NotNull SaveWordsWithCluesCommand command) {
        var list = new ArrayList<>(command.wordsAndClues().stream()
                .map(w ->
                        new WordWithClue(w.word().toLowerCase(), w.clue()))
                .toList());
        wordClueRepository.saveAllWordsWithClues(list, command.theme(), command.language(),
                command.provider(), command.model());
    }

    private List<String> fetchClues(@NotNull List<@NotBlank String> words, @NotBlank String theme,
                                    @NotBlank String language, @NotBlank String provider,
                                    @NotBlank String model) {
        if (words.isEmpty()) {
            return Collections.emptyList();
        }
        var clues = new LinkedList<String>();
        var details = new PromptDetails(provider, model);
        while (clues.size() < words.size()) {
            var wordsLeft = words.subList(clues.size(), words.size());
            var prompt = wordPromptBuilder.generateClues(new GenerateCluesCommand(wordsLeft, theme, language));
            var response = promptSender.send(prompt, details).text();
            var newClues = (GeneratedCluesResponse) objectMapper.readValue(response, prompt.responseType());
            if (newClues.clues() == null || newClues.clues().isEmpty()) {
                break;
            }
            int remaining = words.size() - clues.size();

            clues.addAll(
                    newClues.clues().stream()
                            .limit(remaining)
                            .toList()
            );
        }
        return clues;
    }
}
