package com.rahul.fitness.userservice;

import jakarta.validation.constraints.*;

public record CreateUserRequest(@NotBlank String name,
                                @NotBlank @Email String email) {}