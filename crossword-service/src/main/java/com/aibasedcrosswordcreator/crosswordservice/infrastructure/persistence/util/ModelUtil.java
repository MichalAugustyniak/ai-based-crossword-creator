package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.util;

import com.aibasedcrosswordcreator.crosswordservice.domain.exception.ModelNotFoundException;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlModelEntity;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.MySqlModelRepository;

public class ModelUtil {
    public static MySqlModelEntity findModel(String name, MySqlModelRepository repository) {
        return repository.findByName(name)
                .orElseThrow(() -> new ModelNotFoundException(String.format("Model '%s' not found", name)));
    }
}
