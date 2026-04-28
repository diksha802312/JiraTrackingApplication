package org.example.jirasystem.service;

import jakarta.transaction.Transactional;
import org.example.jirasystem.api.dto.CreateIssueRequest;
import org.example.jirasystem.api.dto.IssueCommentResponse;
import org.example.jirasystem.api.dto.IssueResponse;
import org.example.jirasystem.domain.IssueComment;
import org.example.jirasystem.domain.Issue;
import org.example.jirasystem.domain.IssueStatus;
import org.example.jirasystem.exception.InvalidIssueTransitionException;
import org.example.jirasystem.exception.IssueNotFoundException;
import org.example.jirasystem.repository.IssueRepository;
import org.example.jirasystem.service.workflow.IssueTransitionRule;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.time.Instant;

@Service
public class IssueServiceImpl implements IssueService {

    private final IssueRepository issueRepository;
    private final IssueMapper issueMapper;
    private final IssueTransitionRule issueTransitionRule;

    public IssueServiceImpl(IssueRepository issueRepository,
                            IssueMapper issueMapper,
                            IssueTransitionRule issueTransitionRule) {
        this.issueRepository = issueRepository;
        this.issueMapper = issueMapper;
        this.issueTransitionRule = issueTransitionRule;
    }

    @Override
    @Transactional
    public IssueResponse createIssue(CreateIssueRequest request) {
        Issue issue = new Issue();
        issue.setTitle(request.title().trim());
        issue.setStoryPoints(request.storyPoints());
        issue.setSeverity(request.severity());
        issue.setStatus(IssueStatus.START);
        issue.setAssignees(normalizeAssignees(request.assignees()));

        Issue saved = issueRepository.save(issue);
        return issueMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public IssueResponse transitionIssue(Long issueId, IssueStatus targetStatus, Set<String> assignees) {
        try {
            Issue issue = issueRepository.findById(issueId)
                    .orElseThrow(() -> new IssueNotFoundException(issueId));

            IssueStatus currentStatus = issue.getStatus();
            Set<String> normalizedTransitionAssignees = normalizeAssignees(assignees);
            if (!normalizedTransitionAssignees.isEmpty()) {
                issue.setAssignees(normalizedTransitionAssignees);
            }

            if (currentStatus == IssueStatus.START
                    && targetStatus == IssueStatus.IN_PROGRESS
                    && (issue.getAssignees() == null || issue.getAssignees().isEmpty())) {
                throw new IllegalArgumentException("Assignee is required before moving issue to IN_PROGRESS");
            }

            if (!issueTransitionRule.canTransition(currentStatus, targetStatus)) {
                throw new InvalidIssueTransitionException(currentStatus, targetStatus);
            }

            issue.setStatus(targetStatus);
            Issue updated = issueRepository.save(issue);
            return issueMapper.toResponse(updated);
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new IllegalStateException("Issue was updated by another request. Please retry.");
        }
    }

    @Override
    @Transactional
    public List<IssueResponse> findIssues(String assignee, IssueStatus status) {
        List<Issue> issues;
        boolean hasAssignee = assignee != null && !assignee.isBlank();

        if (status != null && hasAssignee) {
            issues = issueRepository.findByStatusAndAssigneesContaining(status, assignee.trim());
        } else if (status != null) {
            issues = issueRepository.findByStatus(status);
        } else if (hasAssignee) {
            issues = issueRepository.findByAssigneesContaining(assignee.trim());
        } else {
            issues = issueRepository.findAll();
        }

        return issues.stream().map(issueMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public IssueCommentResponse addComment(Long issueId, String commentText) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new IssueNotFoundException(issueId));

        String normalizedComment = commentText == null ? "" : commentText.trim();
        if (normalizedComment.isBlank()) {
            throw new IllegalArgumentException("Comment is required");
        }

        IssueComment comment = new IssueComment(normalizedComment, Instant.now());
        issue.getComments().add(comment);
        Issue updated = issueRepository.save(issue);
        IssueComment latest = updated.getComments().get(updated.getComments().size() - 1);
        return new IssueCommentResponse(latest.getText(), latest.getCreatedAt());
    }

    @Override
    @Transactional
    public List<IssueCommentResponse> getComments(Long issueId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new IssueNotFoundException(issueId));

        return issue.getComments().stream()
                .map(comment -> new IssueCommentResponse(comment.getText(), comment.getCreatedAt()))
                .toList();
    }

    private Set<String> normalizeAssignees(Set<String> assignees) {
        if (assignees == null || assignees.isEmpty()) {
            return java.util.Collections.emptySet();
        }

        return assignees.stream()
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(java.util.stream.Collectors.toSet());
    }
}
