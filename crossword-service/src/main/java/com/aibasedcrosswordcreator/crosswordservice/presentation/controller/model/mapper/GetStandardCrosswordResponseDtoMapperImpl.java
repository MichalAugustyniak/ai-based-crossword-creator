package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.mapper;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordResult;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.IdentifierDisplayMode;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.GetPlacedWordResponseDto;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.GetStandardCrosswordResponseDto;

public class GetStandardCrosswordResponseDtoMapperImpl
        implements GetStandardCrosswordResponseDtoMapper {

    @Override
    public GetStandardCrosswordResponseDto map(GetStandardCrosswordResult crossword) {
        var body = new String[crossword.height()][crossword.width()];

        crossword.words().forEach(word -> {
            var h = word.coordinates().hIndex();
            var w = word.coordinates().wIndex();

            if (crossword.identifierDisplayMode() == IdentifierDisplayMode.SEPARATE_CELL) {
                if (StandardCrossword.PlacedWord.Orientation.HORIZONTAL.toString()
                        .equals(word.orientation())) {
                    body[h][w - 1] = word.identifier();
                } else {
                    body[h - 1][w] = word.identifier();
                }
            }

            for (int i = 0; i < word.text().length(); i++) {
                if (StandardCrossword.PlacedWord.Orientation.HORIZONTAL.toString()
                        .equals(word.orientation())) {
                    body[h][w + i] = String.valueOf(word.text().charAt(i));
                } else {
                    body[h + i][w] = String.valueOf(word.text().charAt(i));
                }
            }
        });

        var words = crossword.words().stream()
                .map(GetPlacedWordResponseDto::fromApplication)
                .toList();

        return new GetStandardCrosswordResponseDto(
                crossword.id(),
                crossword.theme(),
                crossword.height(),
                crossword.width(),
                crossword.language(),
                crossword.creator(),
                body,
                words,
                crossword.identifierDisplayMode()
        );
    }
}
