package com.aibasedcrosswordcreator.userservice.service;

import com.aibasedcrosswordcreator.userservice.dto.*;
import com.aibasedcrosswordcreator.userservice.exception.NotImplementedException;
import com.aibasedcrosswordcreator.userservice.exception.UserNotFoundException;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class UserService {
    private final RealmResource realmResource;

    public UserResponse getUser(@NotNull UserByUsernameRequest request) {
        var user = realmResource.users().searchByUsername(request.username(), null)
                .getFirst();

        if (user == null) {
            throw new UserNotFoundException(String.format("User '%s' not found", request.username()));
        }

        return Optional.ofNullable(
                realmResource.users()
                        .get(user.getId()))
                .map(userResource ->
                        new UserResponse(
                                userResource.toRepresentation().getId(),
                                userResource.toRepresentation().getUsername(),
                                new HashSet<>(userResource.roles()
                                        .realmLevel()
                                        .listAll()
                                        .stream()
                                        .map(RoleRepresentation::getName)
                                        .collect(Collectors.toSet()))
                        )
                )
                .orElseThrow(() -> new UserNotFoundException(String.format("User '%s' not found", request.username())));

    }

    public UserResponse getUser(@NotNull UserByIdRequest request) {
        return Optional.ofNullable(
                        realmResource.users()
                                .get(request.id())
                )
                .map(user ->
                        new UserResponse(
                                user.toRepresentation().getId(),
                                user.toRepresentation().getUsername(),
                                new HashSet<>(user.roles().realmLevel().listAll().stream().map(RoleRepresentation::getName).toList()))
                )
                .orElseThrow(() -> new UserNotFoundException(String.format("User '%s' not found", request.id())));
    }

    public void updateUser(@NotNull UserUpdateRequest request) {
        throw new NotImplementedException("User update not implemented yet");
    }

    public void createUser(@NotNull UserCreationRequest request) {
        var user = new UserRepresentation();

        var credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.password());
        credential.setTemporary(false);

        user.setCredentials(List.of(credential));

        user.setUsername(request.username());
        user.setEnabled(true);

        try (var response = realmResource
                .users()
                .create(user)) {
           var status = response.getStatus();

           if (status != 201 && status != 200) {
               throw new IllegalStateException("Cannot create user: " +
                       response.getStatusInfo().getReasonPhrase());
           }
        }
    }
}
