package com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.util;

import com.aibasedcrosswordcreator.crosswordservice.domain.exception.ThemeNotFoundException;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.model.MySqlThemeEntity;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.persistence.MySqlThemeRepository;

public class ThemeUtil {
    public static MySqlThemeEntity findThemeByName(String name, MySqlThemeRepository repository) {
        return repository.findByName(name)
                .orElseThrow(() -> new ThemeNotFoundException(String.format("Theme '%s' not found", name)));
    }

    public static MySqlThemeEntity findOrCreateAndSave(String name, MySqlThemeRepository repository) {
        return repository.findByName(name)
                .orElseGet(() -> {
                    MySqlThemeEntity theme = new MySqlThemeEntity();
                    theme.setName(name);
                    return repository.save(theme);
                });
    }
}
