package org.example.jirasystem.repository;

import org.example.jirasystem.domain.Issue;
import org.example.jirasystem.domain.IssueStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueRepository extends JpaRepository<Issue, Long> {
    List<Issue> findByStatus(IssueStatus status);

    List<Issue> findByAssigneesContaining(String assignee);

    List<Issue> findByStatusAndAssigneesContaining(IssueStatus status, String assignee);
}
