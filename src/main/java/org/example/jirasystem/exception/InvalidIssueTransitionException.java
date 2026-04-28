package org.example.jirasystem.exception;

import org.example.jirasystem.domain.IssueStatus;

public class InvalidIssueTransitionException extends RuntimeException {
    public InvalidIssueTransitionException(IssueStatus from, IssueStatus to) {
        super("Cannot transition issue from " + from + " to " + to);
    }
}
