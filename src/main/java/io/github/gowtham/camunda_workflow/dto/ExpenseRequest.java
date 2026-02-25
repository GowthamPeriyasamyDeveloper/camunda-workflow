package io.github.gowtham.camunda_workflow.dto;

public record ExpenseRequest(
        String employeeName,
        Double amount
) {}
