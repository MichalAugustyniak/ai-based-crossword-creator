
package com.aibasedcrosswordcreator.crosswordservice.domain.model.mapper;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.CrosswordDraft;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.CrosswordDraftWord;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.WordCluePair;

import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class StandardCrosswordMapper {

    public static StandardCrossword mapToStandardCrossword(
            CrosswordDraft draft,
            List<WordCluePair> pairs,
            String theme,
            String language,
            String creator,
            String provider,
            String model
    ) {
        var words = mapToPlacedWords(draft.getWords(), pairs);

        return new StandardCrossword(
                draft.getWidth(),
                draft.getHeight(),
                creator,
                theme,
                language,
                provider,
                model,
                words,
                draft.getIdentifierDisplayMode()
        );
    }

    public static StandardCrossword mapToStandardCrossword(
            CrosswordDraft draft,
            List<WordCluePair> pairs,
            String theme,
            String language,
            String creator
    ) {
        return mapToStandardCrossword(
                draft, pairs, theme, language, creator, null, null
        );
    }

    private static StandardCrossword.PlacedWord mapToPlacedWord(
            CrosswordDraftWord word,
            String clue
    ) {
        var start = word.getStartPoint();
        var orientation = StandardCrossword.PlacedWord.Orientation
                .valueOf(word.getOrientation().toString());

        return new StandardCrossword.PlacedWord(
                start.wIndex(),
                start.hIndex(),
                word.getContent(),
                clue,
                orientation,
                word.getIdentifier()
        );
    }

    private static Set<StandardCrossword.PlacedWord> mapToPlacedWords(
            List<CrosswordDraftWord> words,
            List<WordCluePair> pairs
    ) {
        var wordClues = pairs.stream()
                .collect(Collectors.groupingBy(
                        WordCluePair::word,
                        HashMap::new,
                        Collectors.mapping(WordCluePair::clue, Collectors.toList())
                ));

        var usedClues = new HashMap<String, Integer>();

        return words.stream()
                .map(word -> {
                    var content = word.getContent();
                    var clues = wordClues.get(content);
                    var index = usedClues.merge(content, 1, Integer::sum) - 1;

                    if (clues == null || index >= clues.size()) {
                        throw new IllegalArgumentException(
                                "Word clue pairs list doesn't include word placed on crossword: " + content
                        );
                    }

                    var clue = clues.get(index);

                    if (clue == null) {
                        throw new IllegalArgumentException(
                                "Clue cannot be null for word: " + content
                        );
                    }

                    return mapToPlacedWord(word, clue);
                })
                .collect(Collectors.toSet());
    }
}
