package org.example.jirasystem.exception;

public class IssueNotFoundException extends RuntimeException {
    public IssueNotFoundException(Long issueId) {
        super("Issue with id " + issueId + " not found");
    }
}
