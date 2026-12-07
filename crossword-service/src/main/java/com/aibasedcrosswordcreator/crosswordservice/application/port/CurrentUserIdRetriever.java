package com.aibasedcrosswordcreator.crosswordservice.application.port;

import java.util.Optional;

public interface CurrentUserIdRetriever {
    Optional<String> retrieve();
}
