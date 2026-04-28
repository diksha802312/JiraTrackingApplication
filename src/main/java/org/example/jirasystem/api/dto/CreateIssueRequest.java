package org.example.jirasystem.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.example.jirasystem.domain.IssueSeverity;

import java.util.Set;

public record CreateIssueRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title cannot exceed 200 characters")
        String title,

        @NotNull(message = "Story points is required")
        @Min(value = 1, message = "Story points must be at least 1")
        @Max(value = 100, message = "Story points must be <= 100")
        Integer storyPoints,

        @NotNull(message = "Severity is required")
        IssueSeverity severity,

        Set<@NotBlank(message = "Assignee name cannot be blank") String> assignees
) {
}
