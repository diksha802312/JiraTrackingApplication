package org.example.jirasystem.api.dto;

import jakarta.validation.constraints.NotNull;
import org.example.jirasystem.domain.IssueStatus;

import java.util.Set;

public record TransitionIssueRequest(
        @NotNull(message = "Target status is required")
        IssueStatus targetStatus,
        Set<String> assignees
) {
}
