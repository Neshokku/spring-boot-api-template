package com.template.api.iam.domain.model.commands;

public record CreateUserCommand(
    String username,
    String password
) {}
