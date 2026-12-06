package com.template.api.iam.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;

public record LoginResource(@NotBlank String username, @NotBlank String password) {}