package com.template.api.iam.interfaces.rest.transform;

import com.template.api.iam.domain.model.aggregates.User;
import com.template.api.iam.interfaces.rest.resources.UserResource;

public class UserResourceFromEntityAssembler {
    public static UserResource toResourceFromEntity(User entity) {
        return new UserResource(entity.getId(), entity.getUsername(), entity.getRole().toString());
    }
}
