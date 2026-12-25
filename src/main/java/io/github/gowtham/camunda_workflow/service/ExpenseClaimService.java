package io.github.gowtham.camunda_workflow.service;

import io.github.gowtham.camunda_workflow.domain.ExpenseClaim;
import io.github.gowtham.camunda_workflow.domain.ExpenseStatus;
import io.github.gowtham.camunda_workflow.repository.ExpenseClaimRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Keeps the {@link ExpenseClaim} business record in step with the expense
 * approval process, and serves read queries.
 */
@Service
public class ExpenseClaimService {

    private final ExpenseClaimRepository repository;

    public ExpenseClaimService(ExpenseClaimRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ExpenseClaim create(String employeeName, Double amount, String processInstanceId) {
        return repository.save(new ExpenseClaim(employeeName, amount, processInstanceId));
    }

    @Transactional
    public void updateStatus(String processInstanceId, ExpenseStatus status) {
        repository.findByProcessInstanceId(processInstanceId).ifPresent(claim -> {
            claim.updateStatus(status);
            repository.save(claim);
        });
    }

    @Transactional(readOnly = true)
    public List<ExpenseClaim> findAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<ExpenseClaim> findByStatus(ExpenseStatus status) {
        return repository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional(readOnly = true)
    public Optional<ExpenseClaim> findById(Long id) {
        return repository.findById(id);
    }
}
