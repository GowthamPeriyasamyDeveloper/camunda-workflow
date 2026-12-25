package io.github.gowtham.camunda_workflow.repository;

import io.github.gowtham.camunda_workflow.domain.LoanApplication;
import io.github.gowtham.camunda_workflow.domain.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    Optional<LoanApplication> findByProcessInstanceId(String processInstanceId);

    List<LoanApplication> findByStatusOrderByCreatedAtDesc(LoanStatus status);

    List<LoanApplication> findAllByOrderByCreatedAtDesc();
}
