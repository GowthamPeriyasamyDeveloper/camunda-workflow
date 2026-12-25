package io.github.gowtham.camunda_workflow.domain;

/**
 * Lifecycle of an {@link ExpenseClaim}. The expense process is driven entirely
 * by human tasks, so status advances as those tasks are completed.
 */
public enum ExpenseStatus {
    /** Claim submitted; awaiting manager approval. */
    SUBMITTED,
    /** Manager approved; routed to Finance (<= 5000) or Director (> 5000). */
    UNDER_REVIEW,
    /** Fully approved. */
    APPROVED
}
