package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordsResult;
import com.aibasedcrosswordcreator.crosswordservice.application.port.StandardCrosswordFetcher;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GetStandardCrosswordsCommand;
import com.aibasedcrosswordcreator.crosswordservice.domain.exception.LanguageNotFoundException;
import com.aibasedcrosswordcreator.crosswordservice.domain.exception.ModelNotFoundException;
import com.aibasedcrosswordcreator.crosswordservice.domain.exception.ProviderNotFoundException;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.CrosswordId;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.StandardCrosswordRepository;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.StandardCrosswordSaver;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.*;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.mapper.MySqlStandardCrosswordEntityMapper;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.util.*;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class MySqlStandardCrosswordOperations implements StandardCrosswordSaver,
        StandardCrosswordRepository, StandardCrosswordFetcher {
    private final MySqlStandardCrosswordRepository standardCrosswordRepository;
    private final MySqlThemeRepository themeRepository;
    private final MySqlLanguageRepository languageRepository;
    private final MySqlProviderModelRepository providerModelRepository;
    private final MySqlProviderRepository providerRepository;
    private final MySqlModelRepository modelRepository;
    private final MySqlClueRepository clueRepository;
    private final MySqlWordRepository wordRepository;


    @Override
    @Transactional
    public StandardCrossword save(StandardCrossword standardCrossword) {
        var language = LanguageUtil.findOrCreateAndSave(
                standardCrossword.language(), languageRepository
        );
        var theme = ThemeUtil.findOrCreateAndSave(
                standardCrossword.theme(), themeRepository
        );

        var providerModel = standardCrossword.provider() != null
                && standardCrossword.model() != null
                ? ProviderModelUtil.findOrCreateAndSave(
                standardCrossword.provider(),
                standardCrossword.model(),
                providerModelRepository,
                providerRepository,
                modelRepository
        )
                : null;

        var cluesByWord = findOrCreateClues(
                standardCrossword, theme, language, providerModel
        );

        var crossword = standardCrosswordRepository
                .findByUuidFetchedThemeAndCoordinatesAndClueAndWordAndLanguage(
                        standardCrossword.id().value()
                )
                .orElseGet(() -> createMySqlStandardCrosswordEntity(standardCrossword));

        updateCoordinates(crossword, standardCrossword, cluesByWord);

        crossword.setLanguage(language);
        crossword.setTheme(theme);
        crossword.setProviderModel(providerModel);
        crossword.setIdentifierDisplayMode(standardCrossword.identifierDisplayMode());
        crossword.setHeight(standardCrossword.height());
        crossword.setWidth(standardCrossword.width());

        var saved = standardCrosswordRepository.save(crossword);

        log.debug(
                "Crossword saved with theme: {}, provider: {}, model: {}",
                theme.getName(),
                providerModel == null || providerModel.getProvider() == null ? null : providerModel.getProvider().getName(),
                providerModel == null || providerModel.getModel() == null ? null : providerModel.getModel().getName()
        );

        return saved.toDomain();
    }

    private Map<String, MySqlClueEntity> findOrCreateClues(
            StandardCrossword standardCrossword,
            MySqlThemeEntity theme,
            MySqlLanguageEntity language,
            MySqlProviderModelEntity providerModel
    ) {
        var words = standardCrossword.words();

        var wordsAsStrings = words.stream()
                .map(StandardCrossword.PlacedWord::text)
                .collect(Collectors.toSet());

        var savedClues = providerModel == null
                ? clueRepository.findAllByTextInAndThemeAndLanguageAndProviderModelIsNullFetchedWord(
                wordsAsStrings, theme, language)
                : clueRepository.findAllByTextInAndThemeAndLanguageAndProviderModelFetchedWord(
                wordsAsStrings, theme, language, providerModel);

        var cluesByWord = savedClues.stream()
                .collect(Collectors.toMap(
                        clue -> clue.getWord().getText(),
                        Function.identity()
                ));

        var savedWords = wordRepository.findAllByTextIn(wordsAsStrings);

        var wordsByText = savedWords.stream()
                .collect(Collectors.toMap(
                        MySqlWordEntity::getText,
                        Function.identity()
                ));

        var wordsToSave = new HashMap<String, MySqlWordEntity>();
        var cluesToSave = new ArrayList<MySqlClueEntity>();

        for (var placedWord : words) {
            var existingClue = cluesByWord.get(placedWord.text());

            if (existingClue != null) {
                validateClue(placedWord, existingClue);
                continue;
            }

            var word = wordsByText.get(placedWord.text());

            if (word == null) {
                word = wordsToSave.computeIfAbsent(
                        placedWord.text(),
                        text -> MySqlWordEntity.builder()
                                .text(text)
                                .build()
                );
            }

            var clue = MySqlClueEntity.builder()
                    .text(placedWord.clue())
                    .word(word)
                    .theme(theme)
                    .language(language)
                    .providerModel(providerModel)
                    .build();

            cluesToSave.add(clue);
            cluesByWord.put(placedWord.text(), clue);
        }


        var savedWordsByText = wordsToSave.isEmpty()
                ? Map.<String, MySqlWordEntity>of()
                : wordRepository.saveAll(wordsToSave.values())
                .stream()
                .collect(Collectors.toMap(
                        MySqlWordEntity::getText,
                        Function.identity()
                ));

        for (var clue : cluesToSave) {
            var word = clue.getWord();

            if (word.getId() == null) {
                clue.setWord(savedWordsByText.get(word.getText()));
            }
        }

        if (!cluesToSave.isEmpty()) {
            var persistedClues = clueRepository.saveAll(cluesToSave);

            for (var clue : persistedClues) {
                cluesByWord.put(clue.getWord().getText(), clue);
            }
        }

        return cluesByWord;

    }

    private void validateClue(
            StandardCrossword.PlacedWord placedWord,
            MySqlClueEntity clue
    ) {
        if (!placedWord.clue().equals(clue.getText())) {
            throw new IllegalArgumentException(
                    """
                    Clue already saved for this word, theme, language, provider and model.
                    Saved: '%s'. Requested: '%s'
                    """.formatted(clue.getText(), placedWord.clue())
            );
        }
    }

    private void updateCoordinates(
            MySqlStandardCrosswordEntity crossword,
            StandardCrossword standardCrossword,
            Map<String, MySqlClueEntity> cluesByWord
    ) {
        var coordinates = crossword.getCoordinates();

        var wordsAsStrings = standardCrossword.words().stream()
                .map(StandardCrossword.PlacedWord::text)
                .collect(Collectors.toSet());

        coordinates.removeIf(coordinate ->
                !wordsAsStrings.contains(coordinate.getClue().getWord().getText())
        );

        var coordinatesByWord = coordinates.stream()
                .collect(Collectors.toMap(
                        coordinate -> coordinate.getClue().getWord().getText(),
                        Function.identity()
                ));

        for (var placedWord : standardCrossword.words()) {
            var coordinate = coordinatesByWord.get(placedWord.text());

            if (coordinate == null) {
                coordinate = MySqlCoordinatesEntity.builder()
                        .crossword(crossword)
                        .clue(cluesByWord.get(placedWord.text()))
                        .build();

                coordinates.add(coordinate);
                coordinatesByWord.put(placedWord.text(), coordinate);
            }

            coordinate.setX(placedWord.x());
            coordinate.setY(placedWord.y());
            coordinate.setIdentifier(placedWord.identifier());
            coordinate.setOrientation(placedWord.orientation().toString());
            coordinate.setClue(cluesByWord.get(placedWord.text()));
        }

        crossword.setCoordinates(coordinates);
    }


    @Override
    public Optional<StandardCrossword> findById(CrosswordId id) {
        return standardCrosswordRepository.findByUuidFetchedThemeAndCoordinatesAndClueAndWordAndLanguage(id.value())
                .map(MySqlStandardCrosswordEntity::toDomain);
    }

    @Override
    public GetStandardCrosswordsResult fetch(@NotNull GetStandardCrosswordsCommand command) {
        var specification = Specification.<MySqlStandardCrosswordEntity>unrestricted();
        try {
            if (command.creator() != null) {
                specification = specification.and(StandardCrosswordUtil.getCreatorSpecification(command.creator()));
            }
            if (command.theme() != null) {
                var theme = ThemeUtil.findThemeByName(command.theme(), themeRepository);
                specification = specification.and(StandardCrosswordUtil.getThemeSpecification(theme));
            }
            if (command.language() != null) {
                var language = LanguageUtil.findLanguageByName(command.language(), languageRepository);
                specification = specification.and(StandardCrosswordUtil.getLanguageSpecification(language));
            }
            if (command.provider() != null) {
                var provider = ProviderUtil.findProvider(command.provider(), providerRepository);
                specification = specification.and(StandardCrosswordUtil.getProviderSpecification(provider));
            }
            if (command.model() != null) {
                var model = ModelUtil.findModel(command.model(), modelRepository);
                specification = specification.and(StandardCrosswordUtil.getModelSpecification(model));
            }
            if (command.height() != null) {
                specification = specification.and(StandardCrosswordUtil.getHeightSpecification(command.height()));
            }
            if (command.width() != null) {
                specification = specification.and(StandardCrosswordUtil.getWidthSpecification(command.width()));
            }
            var crosswords = standardCrosswordRepository.findAll(specification, PageRequest.of(command.page(), command.size()));
            var results = crosswords.get()
                    .map(MySqlStandardCrosswordEntityMapper::mapToGetStandardCrosswordResult)
                    .toList();

            return new GetStandardCrosswordsResult(
                    crosswords.getTotalPages(),
                    crosswords.getNumberOfElements(),
                    crosswords.getTotalElements(),
                    results
            );
        } catch (LanguageNotFoundException | ProviderNotFoundException | ModelNotFoundException e) {
            return new GetStandardCrosswordsResult(
                    1,
                    0,
                    0,
                    Collections.emptyList()
            );
        }
    }

    private MySqlStandardCrosswordEntity createMySqlStandardCrosswordEntity(
            StandardCrossword standardCrossword
    ) {
        var entity = new MySqlStandardCrosswordEntity();

        entity.setUuid(standardCrossword.id().value());
        entity.setWidth(standardCrossword.width());
        entity.setHeight(standardCrossword.height());
        entity.setCreator(standardCrossword.creator());
        entity.setCreatedAt(standardCrossword.createdAt());
        entity.setCoordinates(new HashSet<>());

        return entity;
    }
}
