package io.github.gowtham.camunda_workflow.controller;

import io.github.gowtham.camunda_workflow.domain.LoanStatus;
import io.github.gowtham.camunda_workflow.dto.LoanApplicationDto;
import io.github.gowtham.camunda_workflow.service.LoanApplicationService;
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
 * Read-only query API over persisted loan applications.
 */
@Tag(name = "Loan queries", description = "Query persisted loan applications")
@RestController
@RequestMapping("/api/loans")
public class LoanQueryController {

    private final LoanApplicationService loanApplicationService;

    public LoanQueryController(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    /**
     * List loan applications, newest first. Optionally filter by status.
     * Example: GET /api/loans            GET /api/loans?status=APPROVED
     */
    @Operation(summary = "List loan applications, newest first (optional status filter)")
    @GetMapping
    public List<LoanApplicationDto> list(@RequestParam(required = false) LoanStatus status) {
        var loans = (status == null)
                ? loanApplicationService.findAll()
                : loanApplicationService.findByStatus(status);
        return loans.stream().map(LoanApplicationDto::from).toList();
    }

    /** Fetch one loan application by its database id; 404 if not found. */
    @Operation(summary = "Fetch one loan application by id (404 if missing)")
    @GetMapping("/{id}")
    public LoanApplicationDto get(@PathVariable Long id) {
        return loanApplicationService.findById(id)
                .map(LoanApplicationDto::from)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No loan application with id " + id));
    }
}
