package io.github.gowtham.camunda_workflow.controller;

import io.github.gowtham.camunda_workflow.domain.ExpenseStatus;
import io.github.gowtham.camunda_workflow.dto.ExpenseClaimDto;
import io.github.gowtham.camunda_workflow.service.ExpenseClaimService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Read-only query API over persisted expense claims.
 */
@Tag(name = "Expense queries", description = "Query persisted expense claims")
@RestController
@RequestMapping("/api/expenses")
public class ExpenseQueryController {

    private final ExpenseClaimService expenseClaimService;

    public ExpenseQueryController(ExpenseClaimService expenseClaimService) {
        this.expenseClaimService = expenseClaimService;
    }

    /**
     * List expense claims, newest first. Optionally filter by status.
     * Example: GET /api/expenses         GET /api/expenses?status=APPROVED
     */
    @Operation(summary = "List expense claims, newest first (optional status filter)")
    @GetMapping
    public List<ExpenseClaimDto> list(@RequestParam(required = false) ExpenseStatus status) {
        var claims = (status == null)
                ? expenseClaimService.findAll()
                : expenseClaimService.findByStatus(status);
        return claims.stream().map(ExpenseClaimDto::from).toList();
    }

    /** Fetch one expense claim by its database id; 404 if not found. */
    @Operation(summary = "Fetch one expense claim by id (404 if missing)")
    @GetMapping("/{id}")
    public ExpenseClaimDto get(@PathVariable Long id) {
        return expenseClaimService.findById(id)
                .map(ExpenseClaimDto::from)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No expense claim with id " + id));
    }
}
