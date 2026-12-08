package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model;

import java.util.List;

public record GetStandardCrosswordsResponseDto(
        int totalPages,
        int numberOfElements,
        long totalElements,
        List<GetStandardCrosswordResponseDto> crosswords
) {
}
