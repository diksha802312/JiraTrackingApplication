package org.example.jirasystem.service.workflow;

import org.example.jirasystem.domain.IssueStatus;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class SimpleIssueTransitionRule implements IssueTransitionRule {

    private static final Map<IssueStatus, Set<IssueStatus>> ALLOWED_TRANSITIONS = Map.of(
            IssueStatus.START, Set.of(IssueStatus.IN_PROGRESS),
            IssueStatus.IN_PROGRESS, Set.of(IssueStatus.COMPLETED),
            IssueStatus.COMPLETED, Set.of()
    );

    @Override
    public boolean canTransition(IssueStatus from, IssueStatus to) {
        return ALLOWED_TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }
}
