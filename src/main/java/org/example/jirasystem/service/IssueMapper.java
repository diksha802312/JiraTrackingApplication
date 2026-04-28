package org.example.jirasystem.service;

import org.example.jirasystem.api.dto.IssueResponse;
import org.example.jirasystem.api.dto.IssueCommentResponse;
import org.example.jirasystem.domain.Issue;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class IssueMapper {
    public IssueResponse toResponse(Issue issue) {
        return new IssueResponse(
                issue.getId(),
                issue.getTitle(),
                issue.getStoryPoints(),
                issue.getSeverity(),
                issue.getStatus(),
                Set.copyOf(issue.getAssignees()),
                mapComments(issue)
        );
    }

    private List<IssueCommentResponse> mapComments(Issue issue) {
        return issue.getComments().stream()
                .map(comment -> new IssueCommentResponse(comment.getText(), comment.getCreatedAt()))
                .toList();
    }
}
