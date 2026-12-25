package io.github.gowtham.camunda_workflow.delegate;

import io.github.gowtham.camunda_workflow.service.LoanApplicationService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Generates a random credit score (0-800), exposes it as the {@code creditScore}
 * process variable that drives the score gateway, and records it on the loan
 * business record.
 */
@Component("checkCreditDelegate")
public class CheckCreditDelegate implements JavaDelegate {

    private static final Logger log = LoggerFactory.getLogger(CheckCreditDelegate.class);

    /** Scores strictly above this route to manual review; the rest are auto-declined. */
    private static final int REVIEW_THRESHOLD = 600;

    private final LoanApplicationService loanApplicationService;

    public CheckCreditDelegate(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    @Override
    public void execute(DelegateExecution execution) {
        int score = (int) (Math.random() * 800);
        execution.setVariable("creditScore", score);

        boolean sufficient = score > REVIEW_THRESHOLD;
        loanApplicationService.recordCreditScore(execution.getProcessInstanceId(), score, sufficient);

        log.info("Credit check complete. Score: {} ({})", score, sufficient ? "review" : "auto-decline");
    }
}
