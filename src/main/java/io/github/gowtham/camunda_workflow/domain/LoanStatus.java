package io.github.gowtham.camunda_workflow.domain;

/**
 * Lifecycle of a {@link LoanApplication}, kept in step with the
 * enterprise loan BPMN process.
 */
public enum LoanStatus {
    /** Application received; credit check not yet run. */
    RECEIVED,
    /** Credit score sufficient (> 600); awaiting a manual underwriter decision. */
    UNDER_REVIEW,
    /** Final decision: approved. */
    APPROVED,
    /** Final decision: declined (auto-declined on low score, or declined at review). */
    DECLINED
}
