package com.aibasedcrosswordcreator.crosswordservice.domain.model;

import java.util.UUID;

public record CrosswordId(String value) {
    public CrosswordId() {
        var id = UUID.randomUUID()
                .toString()
                .replace("-", "");

        this(id.substring(0, Math.min(id.length(), 24)));
    }
}
