package com.aibasedcrosswordcreator.crosswordservice.domain.port;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.CrosswordId;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.StandardCrossword;

import java.util.Optional;

public interface StandardCrosswordRepository {
    Optional<StandardCrossword> findById(CrosswordId id);
}
