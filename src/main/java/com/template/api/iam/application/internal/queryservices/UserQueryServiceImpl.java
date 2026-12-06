package com.template.api.iam.application.internal.queryservices;

import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.template.api.iam.domain.model.aggregates.User;
import com.template.api.iam.domain.model.queries.GetUserByUsernameQuery;
import com.template.api.iam.domain.services.UserQueryService;
import com.template.api.iam.infrastructure.persistence.jpa.repositories.UserRepository;

@Service
public class UserQueryServiceImpl implements UserQueryService {
    private final UserRepository userRepository;

    UserQueryServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> handle(GetUserByUsernameQuery query) {
        var username = query.username().strip().toLowerCase(Locale.ROOT);
        return userRepository.findByUsername(username).filter(User::isActive);
    }
}
