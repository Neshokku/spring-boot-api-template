package com.template.api.iam.domain.model.valueobjects;

import com.template.api.iam.domain.model.aggregates.User;

public record AuthenticatedUser(User user, String token) {

}
