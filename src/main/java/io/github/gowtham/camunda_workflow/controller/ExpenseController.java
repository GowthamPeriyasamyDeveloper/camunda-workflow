package io.github.gowtham.camunda_workflow.controller;

import io.github.gowtham.camunda_workflow.dto.ExpenseRequest;
import io.github.gowtham.camunda_workflow.service.ExpenseClaimService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "Expense process", description = "Start the expense approval workflow")
@RestController
@RequestMapping("/api/expense")
public class ExpenseController {

    private final RuntimeService runtimeService;
    private final ExpenseClaimService expenseClaimService;

    public ExpenseController(RuntimeService runtimeService, ExpenseClaimService expenseClaimService) {
        this.runtimeService = runtimeService;
        this.expenseClaimService = expenseClaimService;
    }

    @Operation(summary = "Start an expense approval process and persist the claim")
    @PostMapping("/start")
    public String startExpenseProcess(@RequestBody ExpenseRequest request) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("employeeName", request.employeeName());
        variables.put("amount", request.amount());

        ProcessInstance instance =
                runtimeService.startProcessInstanceByKey("expense-approval-process", variables);

        // Persist a queryable business record linked to the process instance.
        expenseClaimService.create(request.employeeName(), request.amount(), instance.getId());

        return "Expense Process Started";
    }
}
