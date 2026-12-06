package com.template.api.iam.domain.services;

import java.util.Optional;

import com.template.api.iam.domain.model.aggregates.User;
import com.template.api.iam.domain.model.queries.GetUserByUsernameQuery;

public interface UserQueryService {
    Optional<User> handle(GetUserByUsernameQuery query);
}
