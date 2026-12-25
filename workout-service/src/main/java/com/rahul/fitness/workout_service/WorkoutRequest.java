package com.rahul.fitness.workout_service;

import jakarta.validation.constraints.*;

public record WorkoutRequest(@NotNull Long userId,
                             @NotBlank String type,
                             @Positive int minutes) {}