package com.aibasedcrosswordcreator.authservice.keycloak.dto;

import java.util.List;

public record Account(List<String> roles) {
}
