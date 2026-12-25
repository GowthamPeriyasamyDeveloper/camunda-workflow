package io.github.gowtham.camunda_workflow.dto;

import io.github.gowtham.camunda_workflow.domain.ExpenseClaim;
import io.github.gowtham.camunda_workflow.domain.ExpenseStatus;

import java.time.Instant;

/** JSON view of a persisted expense claim. */
public record ExpenseClaimDto(
        Long id,
        String employeeName,
        Double amount,
        String processInstanceId,
        ExpenseStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static ExpenseClaimDto from(ExpenseClaim claim) {
        return new ExpenseClaimDto(
                claim.getId(),
                claim.getEmployeeName(),
                claim.getAmount(),
                claim.getProcessInstanceId(),
                claim.getStatus(),
                claim.getCreatedAt(),
                claim.getUpdatedAt()
        );
    }
}
