package com.aibasedcrosswordcreator.crosswordservice.application.model;

import java.util.List;

public record GetStandardCrosswordsResult(
        int totalPages,
        int numberOfElements,
        long totalElements,
        List<GetStandardCrosswordResult> crosswords
) {
}
