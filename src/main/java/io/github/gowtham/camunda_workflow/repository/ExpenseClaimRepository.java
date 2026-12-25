package io.github.gowtham.camunda_workflow.repository;

import io.github.gowtham.camunda_workflow.domain.ExpenseClaim;
import io.github.gowtham.camunda_workflow.domain.ExpenseStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseClaimRepository extends JpaRepository<ExpenseClaim, Long> {

    Optional<ExpenseClaim> findByProcessInstanceId(String processInstanceId);

    List<ExpenseClaim> findByStatusOrderByCreatedAtDesc(ExpenseStatus status);

    List<ExpenseClaim> findAllByOrderByCreatedAtDesc();
}
