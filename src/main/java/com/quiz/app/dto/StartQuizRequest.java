package com.quiz.app.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record StartQuizRequest(
        @NotBlank(message = "Username is required")
        String username,
        @Size(min = 1, max = 50, message = "Topic must be between 1 and 50 characters")
        String topic,
        @Min(value = 1, message = "Difficulty must be between 1 and 3")
        @Max(value = 3, message = "Difficulty must be between 1 and 3")
        Integer difficulty,
        @Positive(message = "Limit must be a positive number")
        Integer limit
) {}
