package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.util;

import com.aibasedcrosswordcreator.crosswordservice.domain.exception.LanguageNotFoundException;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlLanguageEntity;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.MySqlLanguageRepository;

public class LanguageUtil {
    public static MySqlLanguageEntity findLanguageByName(String name, MySqlLanguageRepository repository) {
        return repository.findByText(name)
                .orElseThrow(() -> new LanguageNotFoundException(String.format("Language '%s' not found.", name)));
    }

    public static MySqlLanguageEntity findOrCreateAndSave(String name, MySqlLanguageRepository repository) {
        return repository.findByText(name)
                .orElseGet(() -> {
                    MySqlLanguageEntity language = new MySqlLanguageEntity();
                    language.setText(name);
                    return repository.save(language);
                });
    }
}
