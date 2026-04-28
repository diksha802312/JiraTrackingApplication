package org.example.jirasystem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.example.jirasystem.api.dto.CreateIssueRequest;
import org.example.jirasystem.api.dto.IssueResponse;
import org.example.jirasystem.domain.IssueStatus;
import org.example.jirasystem.domain.IssueSeverity;
import org.example.jirasystem.service.IssueService;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class JiraSystemApplicationTests {

    @Autowired
    private IssueService issueService;

    @Test
    void contextLoads() {
    }

    @Test
    void shouldCreateFilterAndTransitionIssue() throws Exception {
        IssueResponse created = issueService.createIssue(
                new CreateIssueRequest("Implement login", 5, IssueSeverity.HIGH, Set.of("alice", "bob"))
        );

        assertEquals(IssueStatus.START, created.status());

        IssueResponse transitioned = issueService.transitionIssue(created.id(), IssueStatus.IN_PROGRESS, Set.of("alice"));
        assertEquals(IssueStatus.IN_PROGRESS, transitioned.status());

        assertFalse(issueService.findIssues("alice", null).isEmpty());

        issueService.addComment(created.id(), "Need to complete by Friday");
        assertFalse(issueService.getComments(created.id()).isEmpty());
    }

    @Test
    void shouldAllowCreateWithoutAssigneeButBlockStartToInProgress() {
        IssueResponse created = issueService.createIssue(
                new CreateIssueRequest("Assignee later", 3, IssueSeverity.MEDIUM, Set.of())
        );

        assertEquals(IssueStatus.START, created.status());
        assertThrows(IllegalArgumentException.class,
                () -> issueService.transitionIssue(created.id(), IssueStatus.IN_PROGRESS, Set.of()));

        IssueResponse transitioned = issueService.transitionIssue(created.id(), IssueStatus.IN_PROGRESS, Set.of("charlie"));
        assertEquals(IssueStatus.IN_PROGRESS, transitioned.status());
    }

}
