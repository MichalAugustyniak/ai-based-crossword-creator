package com.aibasedcrosswordcreator.crosswordservice.application.service.command;

public record GetStandardCrosswordsCommand(
        int size,
        int page,
        Integer height,
        Integer width,
        String provider,
        String model,
        String creator,
        String language,
        String theme
) {
}
