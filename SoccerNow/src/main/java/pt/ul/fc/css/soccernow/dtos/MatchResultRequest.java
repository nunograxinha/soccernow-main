package pt.ul.fc.css.soccernow.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MatchResultRequest(
    @NotNull(message = "Home goals is required")
        @Min(value = 0, message = "Home goals cannot be negative")
        Integer homeGoals,
    @NotNull(message = "Away goals is required")
        @Min(value = 0, message = "Away goals cannot be negative")
        Integer awayGoals) {}
