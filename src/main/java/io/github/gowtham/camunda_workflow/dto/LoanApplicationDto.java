package io.github.gowtham.camunda_workflow.dto;

import io.github.gowtham.camunda_workflow.domain.LoanApplication;
import io.github.gowtham.camunda_workflow.domain.LoanStatus;

import java.time.Instant;

/** JSON view of a persisted loan application. */
public record LoanApplicationDto(
        Long id,
        String applicantName,
        String processInstanceId,
        Integer creditScore,
        LoanStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static LoanApplicationDto from(LoanApplication loan) {
        return new LoanApplicationDto(
                loan.getId(),
                loan.getApplicantName(),
                loan.getProcessInstanceId(),
                loan.getCreditScore(),
                loan.getStatus(),
                loan.getCreatedAt(),
                loan.getUpdatedAt()
        );
    }
}
