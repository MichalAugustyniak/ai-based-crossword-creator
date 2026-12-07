package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.WordCluePair;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.WordClueRepository;
import com.aibasedcrosswordcreator.crosswordservice.domain.port.model.WordWithClue;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.*;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.util.LanguageUtil;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.util.ProviderModelUtil;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.util.ThemeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MySqlWordClueRepository implements WordClueRepository {
    private final MySqlThemeRepository themeRepository;
    private final MySqlLanguageRepository languageRepository;
    private final MySqlClueRepository clueRepository;
    private final MySqlWordRepository wordRepository;
    private final MySqlProviderRepository providerRepository;
    private final MySqlModelRepository modelRepository;
    private final MySqlProviderModelRepository providerModelRepository;

    @Override
    public List<WordCluePair> findAll(String theme, String language, int maxLength) {
        var languageEntity = LanguageUtil.findLanguageByName(language, languageRepository);
        var themeEntity = ThemeUtil.findThemeByName(theme, themeRepository);
        var clueEntities = clueRepository.findByThemeAndLanguageAndProviderModelFetchedWord(themeEntity, languageEntity,
                null, maxLength);
        return clueEntities.stream()
                .map(clue -> new WordCluePair(clue.getWord().getText(), clue.getText()))
                .toList();
    }

    @Override
    public List<WordCluePair> findAll(String theme, String language, String provider, String model, Integer maxLength) {
        var languageEntity = LanguageUtil.findLanguageByName(language, languageRepository);
        var themeEntity = ThemeUtil.findThemeByName(theme, themeRepository);
        var providerModelEntity = ProviderModelUtil.findProviderModel(provider, model, providerRepository,
                modelRepository, providerModelRepository);
        var clueEntities = providerModelEntity != null ? clueRepository
                .findByThemeAndLanguageAndProviderModelFetchedWord(themeEntity, languageEntity, providerModelEntity, maxLength)
                : clueRepository.findByThemeAndLanguageAndProviderModelIsNullFetchedWord(themeEntity, languageEntity, maxLength);
        return clueEntities.stream()
                .map(clueEntity -> new WordCluePair(clueEntity.getWord().getText(), clueEntity.getText()))
                .toList();
    }


    @Override
    @Transactional
    public void saveAllWordsWithClues(
            List<WordWithClue> wordsWithClues,
            String theme,
            String language,
            String provider,
            String model
    ) {
        if (wordsWithClues.isEmpty()) {
            return;
        }

        if ((provider == null) != (model == null)) {
            throw new IllegalArgumentException(
                    "Provider and model must either both be provided or both be null"
            );
        }

        Map<String, WordWithClue> wordWithClueMap = wordsWithClues.stream()
                .collect(Collectors.toMap(
                        wordWithClue -> wordWithClue.word().toLowerCase(Locale.ROOT),
                        wordWithClue -> new WordWithClue(
                                wordWithClue.word().toLowerCase(Locale.ROOT),
                                wordWithClue.clue()
                        )
                ));

        Set<String> wordStrings = wordWithClueMap.keySet();

        var languageEntity = LanguageUtil.findOrCreateAndSave(
                language, languageRepository
        );

        var themeEntity = ThemeUtil.findOrCreateAndSave(
                theme, themeRepository
        );

        var providerModelEntity = provider != null
                ? ProviderModelUtil.findOrCreateAndSave(
                provider,
                model,
                providerModelRepository,
                providerRepository,
                modelRepository
        )
                : null;

        Map<String, MySqlWordEntity> wordEntityMap = wordRepository
                .findAllByTextIn(new ArrayList<>(wordStrings))
                .stream()
                .collect(Collectors.toMap(
                        MySqlWordEntity::getText,
                        Function.identity()
                ));

        wordStrings.forEach(word -> wordEntityMap.computeIfAbsent(
                word,
                w -> MySqlWordEntity.builder()
                        .text(w)
                        .build()
        ));

        List<MySqlClueEntity> existingClues = providerModelEntity == null
                ? clueRepository
                .findAllByTextInAndThemeAndLanguageAndProviderModelIsNullFetchedWord(
                        wordStrings,
                        themeEntity,
                        languageEntity
                )
                : clueRepository
                .findAllByTextInAndThemeAndLanguageAndProviderModelFetchedWord(
                        wordStrings,
                        themeEntity,
                        languageEntity,
                        providerModelEntity
                );

        Map<String, MySqlClueEntity> clueEntityMap = existingClues.stream()
                .collect(Collectors.toMap(
                        clue -> clue.getWord().getText(),
                        Function.identity()
                ));

        List<MySqlClueEntity> newClues = new ArrayList<>();

        for (var entry : wordWithClueMap.entrySet()) {
            String word = entry.getKey();
            WordWithClue wordWithClue = entry.getValue();

            if (wordWithClue.clue() == null) {
                continue;
            }

            MySqlClueEntity existingClue = clueEntityMap.get(word);

            if (existingClue != null) {
                existingClue.setText(wordWithClue.clue());
                continue;
            }

            MySqlClueEntity newClue = MySqlClueEntity.builder()
                    .text(wordWithClue.clue())
                    .word(wordEntityMap.get(word))
                    .theme(themeEntity)
                    .language(languageEntity)
                    .providerModel(providerModelEntity)
                    .build();

            newClues.add(newClue);
        }

        List<MySqlWordEntity> newWords = wordEntityMap.values()
                .stream()
                .filter(word -> word.getId() == null)
                .toList();

        wordRepository.saveAll(newWords);

        clueRepository.saveAll(newClues);
    }


    @Override
    public List<WordWithClue> findWordsWithClues(List<String> words, String theme,
                                                 String language, String provider, String model) {
        var themeEntity = ThemeUtil.findThemeByName(theme, themeRepository);
        var languageEntity = LanguageUtil.findLanguageByName(language, languageRepository);
        var providerModelEntity = provider != null || model != null ? ProviderModelUtil
                .findProviderModel(provider, model, providerRepository,
                modelRepository, providerModelRepository)
                : null;

        var clueEntities = providerModelEntity != null ? clueRepository
                .findAllByTextInAndThemeAndLanguageAndProviderModelFetchedWord(words,
                        themeEntity, languageEntity, providerModelEntity)
                : clueRepository.findAllByTextInAndThemeAndLanguageAndProviderModelIsNullFetchedWord(
                        words, themeEntity, languageEntity);

        var wordStringSet = new HashSet<>(words);

        return clueEntities.stream()
                .filter(clueEntity -> wordStringSet.contains(clueEntity.getWord().getText()))
                .map(clueEntity -> new WordWithClue(clueEntity.getWord().getText(),
                        clueEntity.getText()))
                .toList();
    }
}
