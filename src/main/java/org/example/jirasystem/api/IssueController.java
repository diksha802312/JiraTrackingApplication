package org.example.jirasystem.api;

import jakarta.validation.Valid;
import org.example.jirasystem.api.dto.AddCommentRequest;
import org.example.jirasystem.api.dto.CreateIssueRequest;
import org.example.jirasystem.api.dto.IssueCommentResponse;
import org.example.jirasystem.api.dto.IssueResponse;
import org.example.jirasystem.api.dto.TransitionIssueRequest;
import org.example.jirasystem.domain.IssueStatus;
import org.example.jirasystem.service.IssueService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IssueResponse createIssue(@Valid @RequestBody CreateIssueRequest request) {
        return issueService.createIssue(request);
    }

    @PutMapping("/{id}/transition")
    public IssueResponse transitionIssue(@PathVariable Long id, @Valid @RequestBody TransitionIssueRequest request) {
        return issueService.transitionIssue(id, request.targetStatus(), request.assignees());
    }

    @GetMapping
    public List<IssueResponse> getAllIssues(
            @RequestParam(required = false) String assignee,
            @RequestParam(required = false) IssueStatus status
    ) {
        return issueService.findIssues(assignee, status);
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public IssueCommentResponse addComment(@PathVariable Long id, @Valid @RequestBody AddCommentRequest request) {
        return issueService.addComment(id, request.text());
    }

    @GetMapping("/{id}/comments")
    public List<IssueCommentResponse> getComments(@PathVariable Long id) {
        return issueService.getComments(id);
    }
}
