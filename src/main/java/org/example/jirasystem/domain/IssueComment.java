package org.example.jirasystem.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.Instant;

@Embeddable
public class IssueComment {

    @Column(name = "comment_text", nullable = false, length = 1000)
    private String text;

    @Column(name = "comment_created_at", nullable = false)
    private Instant createdAt;

    protected IssueComment() {
    }

    public IssueComment(String text, Instant createdAt) {
        this.text = text;
        this.createdAt = createdAt;
    }

    public String getText() {
        return text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
