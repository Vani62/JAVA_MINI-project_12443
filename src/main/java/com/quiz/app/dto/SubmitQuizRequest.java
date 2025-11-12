package com.quiz.app.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record SubmitQuizRequest(
        @NotBlank(message = "Username is required")
        String username,
        @Positive(message = "Session timestamp must be positive")
        long sessionStartedAt,
        @NotEmpty(message = "At least one answer is required")
        List<@Valid Answer> answers,
        @PositiveOrZero(message = "Duration must be zero or positive")
        long durationMs
) {
    public record Answer(
            @NotNull(message = "Question id is required")
            Long questionId,
            @NotNull(message = "Selected index is required")
            @Min(value = 0, message = "Selected index must be between 0 and 3")
            @Max(value = 3, message = "Selected index must be between 0 and 3")
            Integer selectedIndex
    ){}
}
