package com.template.api.iam.domain.services;

import java.util.Optional;

import com.template.api.iam.domain.model.aggregates.User;
import com.template.api.iam.domain.model.commands.CreateUserCommand;
import com.template.api.iam.domain.model.commands.SignInCommand;
import com.template.api.iam.domain.model.valueobjects.AuthenticatedUser;

public interface UserCommandService {
    Optional<User> handle(CreateUserCommand command);
    Optional<AuthenticatedUser> handle(SignInCommand command);
}
