package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.mapper;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordResult;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.GetStandardCrosswordResponseDto;

public interface GetStandardCrosswordResponseDtoMapper {
    GetStandardCrosswordResponseDto map(GetStandardCrosswordResult crossword);
}
