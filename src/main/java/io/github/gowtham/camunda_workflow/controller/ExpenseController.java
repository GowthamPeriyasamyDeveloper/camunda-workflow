package io.github.gowtham.camunda_workflow.controller;

import io.github.gowtham.camunda_workflow.dto.ExpenseRequest;
import org.camunda.bpm.engine.RuntimeService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/expense")
public class ExpenseController {

    private final RuntimeService runtimeService;

    public ExpenseController(RuntimeService runtimeService)
    {
        this.runtimeService = runtimeService;
    }

    @PostMapping("/start")
    public String startExpenseProcess(@RequestBody ExpenseRequest request)
    {
        Map<String, Object> variables = new HashMap<>();
        variables.put("employeeName", request.employeeName());
        variables.put("amount", request.amount());

        runtimeService.startProcessInstanceByKey("expense-approval-process", variables);

        return "Expense Process Started";
    }
}