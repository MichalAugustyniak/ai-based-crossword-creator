package com.aibasedcrosswordcreator.crosswordservice.application.port;

import com.aibasedcrosswordcreator.crosswordservice.application.port.model.Prompt;
import com.aibasedcrosswordcreator.crosswordservice.application.port.model.PromptDetails;
import com.aibasedcrosswordcreator.crosswordservice.application.port.model.PromptResponse;

public interface PromptSender {
    PromptResponse send(Prompt prompt, PromptDetails details);
}
