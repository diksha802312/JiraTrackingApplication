package org.example.jirasystem.service.workflow;

import org.example.jirasystem.domain.IssueStatus;

public interface IssueTransitionRule {
    boolean canTransition(IssueStatus from, IssueStatus to);
}
