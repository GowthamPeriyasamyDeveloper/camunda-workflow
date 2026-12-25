package io.github.gowtham.camunda_workflow.service;

import io.github.gowtham.camunda_workflow.domain.LoanApplication;
import io.github.gowtham.camunda_workflow.domain.LoanStatus;
import io.github.gowtham.camunda_workflow.repository.LoanApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Keeps the {@link LoanApplication} business record in step with the
 * enterprise loan process, and serves read queries.
 */
@Service
public class LoanApplicationService {

    private final LoanApplicationRepository repository;

    public LoanApplicationService(LoanApplicationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public LoanApplication create(String applicantName, String processInstanceId) {
        return repository.save(new LoanApplication(applicantName, processInstanceId));
    }

    /** Store the credit score and move to UNDER_REVIEW when it is sufficient. */
    @Transactional
    public void recordCreditScore(String processInstanceId, int score, boolean sufficient) {
        repository.findByProcessInstanceId(processInstanceId).ifPresent(loan -> {
            loan.recordCreditScore(score);
            if (sufficient) {
                loan.updateStatus(LoanStatus.UNDER_REVIEW);
            }
            repository.save(loan);
        });
    }

    @Transactional
    public void updateStatus(String processInstanceId, LoanStatus status) {
        repository.findByProcessInstanceId(processInstanceId).ifPresent(loan -> {
            loan.updateStatus(status);
            repository.save(loan);
        });
    }

    @Transactional(readOnly = true)
    public List<LoanApplication> findAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<LoanApplication> findByStatus(LoanStatus status) {
        return repository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional(readOnly = true)
    public Optional<LoanApplication> findById(Long id) {
        return repository.findById(id);
    }
}
