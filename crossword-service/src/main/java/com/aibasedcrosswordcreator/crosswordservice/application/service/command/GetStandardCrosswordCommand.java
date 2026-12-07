package com.aibasedcrosswordcreator.crosswordservice.application.service.command;

import jakarta.validation.constraints.NotBlank;

public record GetStandardCrosswordCommand(@NotBlank String id) {
}
