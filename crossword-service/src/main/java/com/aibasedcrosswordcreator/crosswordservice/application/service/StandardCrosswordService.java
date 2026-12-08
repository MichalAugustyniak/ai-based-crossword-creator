package com.aibasedcrosswordcreator.crosswordservice.application.service;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordResult;
import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordsResult;
import com.aibasedcrosswordcreator.crosswordservice.application.model.mapper.GetStandardCrosswordResultMapper;
import com.aibasedcrosswordcreator.crosswordservice.application.model.mapper.WordClueMapper;
import com.aibasedcrosswordcreator.crosswordservice.application.port.CurrentUserIdRetriever;
import com.aibasedcrosswordcreator.crosswordservice.application.port.StandardCrosswordFetcher;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateStandardCrosswordCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateWordsCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GetStandardCrosswordCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GetStandardCrosswordsCommand;
import com.aibasedcrosswordcreator.crosswordservice.domain.exception.CrosswordNotFoundException;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.CrosswordGenerator;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.CrosswordId;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.WordCluePair;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.StandardCrosswordRepository;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.StandardCrosswordSaver;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.WordClueRepository;
import com.aibasedcrosswordcreator.crosswordservice.domain.service.PickBestStandardCrosswordGenerator;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

@Service
@Validated
public class StandardCrosswordService {
    private final StandardCrosswordRepository standardCrosswordRepository;
    private final WordService wordService;
    @Value("${crossword-service.iterations}")
    private final int iterations;
    private final StandardCrosswordSaver standardCrosswordSaver;
    private final CurrentUserIdRetriever currentUserIdRetriever;
    private final WordClueRepository wordClueRepository;
    private final StandardCrosswordFetcher standardCrosswordFetcher;
    private final CrosswordGenerator standardCrosswordGenerator;

    public StandardCrosswordService(
            WordService wordService,
            @Value("${crossword-service.iterations}") int iterations,
            StandardCrosswordRepository standardCrosswordRepository,
            StandardCrosswordSaver standardCrosswordSaver,
            CurrentUserIdRetriever currentUserIdRetriever,
            WordClueRepository wordClueRepository,
            StandardCrosswordFetcher standardCrosswordFetcher,
            CrosswordGenerator standardCrosswordGenerator
    ) {
        this.wordService = wordService;
        this.iterations = iterations;
        this.standardCrosswordRepository = standardCrosswordRepository;
        this.standardCrosswordSaver = standardCrosswordSaver;
        this.currentUserIdRetriever = currentUserIdRetriever;
        this.wordClueRepository = wordClueRepository;
        this.standardCrosswordFetcher = standardCrosswordFetcher;
        this.standardCrosswordGenerator = standardCrosswordGenerator;
    }

    public GetStandardCrosswordsResult getCrosswords(@Valid @NotNull GetStandardCrosswordsCommand command) {
        return standardCrosswordFetcher.fetch(command);
    }

    public GetStandardCrosswordResult generateWithoutAi(@Valid @NotNull GenerateStandardCrosswordCommand command) {
        var pairs = wordClueRepository.findAll(command.theme(), command.language(),
                Math.max(command.width(), command.height()));
        if (pairs.isEmpty()) {
            throw new IllegalArgumentException(String.format("Words not found for theme %s", command.theme()));
        }
        return getGetStandardCrosswordResult(command, pairs);
    }

    public GetStandardCrosswordResult generateWithAi(@Valid @NotNull GenerateStandardCrosswordCommand command) {
        var theme = command.theme();
        var language = command.language();
        var provider = command.provider();
        var model = command.model();
        var pairs = new ArrayList<>(wordClueRepository.findAll(
                theme,
                language,
                provider,
                model,
                Math.max(command.width(), command.height())
        ));
        var requiredPairs = Math.max(1, (int) Math.ceil(
                command.width() * command.height() * 0.5
        ));

        if (pairs.size() < requiredPairs) {
            var pairResults = wordService.generateWordCluePairs(new GenerateWordsCommand(command.provider(), command.model(),
                    new GenerateWordsCommand.Details(command.theme(), command.language(), command.height() * command.width(),
                            Math.max(command.height(), command.width()))));
            pairs.addAll(WordClueMapper.mapToWordCluePair(pairResults));
        }
        return getGetStandardCrosswordResult(command, pairs);
    }

    private GetStandardCrosswordResult getGetStandardCrosswordResult(
            @Valid @NotNull GenerateStandardCrosswordCommand command,
            @NotNull List<@Valid @NotNull WordCluePair> pairs
    ) {
        var generator = new PickBestStandardCrosswordGenerator(standardCrosswordGenerator);
        var crossword = generator.generate(pairs, command.theme(), command.language(), command.width(),
                        command.height(), iterations, command.identifierDisplayMode())
                .withCreator(currentUserIdRetriever.retrieve()
                        .orElse(null))
                .withProvider(command.provider())
                .withModel(command.model());
        return GetStandardCrosswordResultMapper.mapToGetStandardCrosswordResult(standardCrosswordSaver.save(crossword));
    }

    public GetStandardCrosswordResult generateCrossword(@Valid @NotNull GenerateStandardCrosswordCommand command) {
        boolean useAi = command.provider() != null || command.model() != null;
        if (useAi) {
            return generateWithAi(command);
        }
        return generateWithoutAi(command);
    }

    public GetStandardCrosswordResult getCrosswordById(@Valid @NotNull GetStandardCrosswordCommand command) {
        var crossword = standardCrosswordRepository.findById(new CrosswordId(command.id()))
                .orElseThrow(() -> new CrosswordNotFoundException("Crossword not found: " + command.id()));
        return GetStandardCrosswordResultMapper.mapToGetStandardCrosswordResult(crossword);
    }
}
