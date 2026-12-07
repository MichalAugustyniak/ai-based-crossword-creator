package com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model;

import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GetStandardCrosswordsCommand;

public record GetCrosswordsRequestDto(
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
    public GetStandardCrosswordsCommand toCommand() {
        return new GetStandardCrosswordsCommand(size, page, height,
                width, provider, model, creator, language, theme);
    }
}
