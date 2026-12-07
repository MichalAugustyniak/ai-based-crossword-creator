package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.util;

import com.aibasedcrosswordcreator.crosswordservice.domain.exception.ProviderNotFoundException;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlProviderEntity;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.MySqlProviderRepository;

public class ProviderUtil {
    public static MySqlProviderEntity findProvider(String name, MySqlProviderRepository repository) {
        return repository.findByName(name)
                .orElseThrow(() -> new ProviderNotFoundException(String.format("Provider '%s' not found.", name)));
    }
}
