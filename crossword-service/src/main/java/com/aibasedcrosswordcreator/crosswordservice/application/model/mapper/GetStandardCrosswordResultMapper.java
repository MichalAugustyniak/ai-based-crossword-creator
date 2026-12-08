package com.aibasedcrosswordcreator.crosswordservice.application.model.mapper;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordResult;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;

public class GetStandardCrosswordResultMapper {
    public static GetStandardCrosswordResult mapToGetStandardCrosswordResult(StandardCrossword crossword) {
        return new GetStandardCrosswordResult(crossword.id().value(),
                crossword.theme(), crossword.height(), crossword.width(),
                crossword.language(), crossword.creator(),
                PlacedWordResultMapper.mapToPlacedWordResults(crossword.words()),
                crossword.identifierDisplayMode());
    }
}
