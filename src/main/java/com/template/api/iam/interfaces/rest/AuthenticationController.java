package com.template.api.iam.interfaces.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.template.api.iam.domain.model.commands.CreateUserCommand;
import com.template.api.iam.domain.model.commands.SignInCommand;
import com.template.api.iam.domain.services.UserCommandService;
import com.template.api.iam.interfaces.rest.resources.LoginResource;
import com.template.api.iam.interfaces.rest.resources.RegisterResource;
import com.template.api.iam.interfaces.rest.resources.TokenResource;
import com.template.api.iam.interfaces.rest.resources.UserResource;
import com.template.api.iam.interfaces.rest.transform.UserResourceFromEntityAssembler;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping(value = "/api/v1/auth", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Authentication", description = "Authentication Endpoints")
public class AuthenticationController {

    private final UserCommandService userCommandService;

    AuthenticationController(
        UserCommandService userCommandService
    ) {
        this.userCommandService = userCommandService;
    }

    @PostMapping("/sign-up")
    public ResponseEntity<UserResource> signUp(@Valid @RequestBody RegisterResource resource) {
        var command = new CreateUserCommand(resource.username(), resource.password());
        return userCommandService.handle(command)
                .map(UserResourceFromEntityAssembler::toResourceFromEntity)
                .map(r -> ResponseEntity.status(HttpStatus.CREATED).body(r))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
    }

    @PostMapping("/sign-in")
    public ResponseEntity<TokenResource> signIn(@Valid @RequestBody LoginResource resource) {
        var command = new SignInCommand(resource.username(), resource.password());
        return userCommandService.handle(command)
                .map(auth -> ResponseEntity.ok(TokenResource.bearer(auth.token())))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
    
}
