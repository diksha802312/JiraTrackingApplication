package org.example.jirasystem.api.dto;

import java.time.Instant;

public record IssueCommentResponse(
        String text,
        Instant createdAt
) {
}
