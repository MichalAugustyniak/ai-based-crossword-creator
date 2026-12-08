package com.aibasedcrosswordcreator.crosswordservice.application.service;

import com.aibasedcrosswordcreator.crosswordservice.application.port.model.Prompt;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateCluesCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GenerateWordsCommand;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.SaveWordsAndGenerateCluesCommand;

public interface WordPromptBuilder {
    Prompt generateWords(GenerateWordsCommand.Details command);

    Prompt generateClues(GenerateCluesCommand command);

    Prompt generateWordsWithClues(GenerateWordsCommand.Details command);
}
