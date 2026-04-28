package org.example.jirasystem.service;

import org.example.jirasystem.api.dto.CreateIssueRequest;
import org.example.jirasystem.api.dto.IssueCommentResponse;
import org.example.jirasystem.api.dto.IssueResponse;
import org.example.jirasystem.domain.IssueStatus;

import java.util.List;
import java.util.Set;

public interface IssueService {
    IssueResponse createIssue(CreateIssueRequest request);

    IssueResponse transitionIssue(Long issueId, IssueStatus targetStatus, Set<String> assignees);

    IssueCommentResponse addComment(Long issueId, String commentText);

    List<IssueCommentResponse> getComments(Long issueId);

    List<IssueResponse> findIssues(String assignee, IssueStatus status);
}
