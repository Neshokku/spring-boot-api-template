package com.template.api.iam.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterResource(
        @NotBlank @Size(min = 3, max = 15) String username,
        @NotBlank @Size(min = 8, max = 72) String password
) {}