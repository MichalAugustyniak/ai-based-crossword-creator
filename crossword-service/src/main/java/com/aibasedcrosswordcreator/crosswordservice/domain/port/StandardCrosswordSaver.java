package com.aibasedcrosswordcreator.crosswordservice.domain.port;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;

public interface StandardCrosswordSaver {
    StandardCrossword save(StandardCrossword standardCrossword);
}
