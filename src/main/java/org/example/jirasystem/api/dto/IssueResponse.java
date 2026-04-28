package org.example.jirasystem.api.dto;

import org.example.jirasystem.domain.IssueStatus;
import org.example.jirasystem.domain.IssueSeverity;

import java.util.List;
import java.util.Set;

public record IssueResponse(
        Long id,
        String title,
        Integer storyPoints,
        IssueSeverity severity,
        IssueStatus status,
        Set<String> assignees,
        List<IssueCommentResponse> comments
) {
}
