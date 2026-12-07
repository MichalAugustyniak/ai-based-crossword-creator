package com.aibasedcrosswordcreator.crosswordservice.application.port;

import com.aibasedcrosswordcreator.crosswordservice.application.model.GetStandardCrosswordsResult;
import com.aibasedcrosswordcreator.crosswordservice.application.service.command.GetStandardCrosswordsCommand;

public interface StandardCrosswordFetcher {
    GetStandardCrosswordsResult fetch(GetStandardCrosswordsCommand command);
}
