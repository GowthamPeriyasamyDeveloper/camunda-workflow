package io.github.gowtham.camunda_workflow.listener;

import io.github.gowtham.camunda_workflow.domain.LoanStatus;
import io.github.gowtham.camunda_workflow.service.LoanApplicationService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.ExecutionListener;
import org.springframework.stereotype.Component;

/**
 * Fires on the enterprise loan end events and records the final outcome on the
 * business record. Wired on both end events; the reached activity id decides
 * the outcome.
 */
@Component("loanOutcomeListener")
public class LoanOutcomeListener implements ExecutionListener {

    private static final String APPROVED_END_EVENT = "EndEvent_Approved";

    private final LoanApplicationService loanApplicationService;

    public LoanOutcomeListener(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    @Override
    public void notify(DelegateExecution execution) {
        LoanStatus outcome = APPROVED_END_EVENT.equals(execution.getCurrentActivityId())
                ? LoanStatus.APPROVED
                : LoanStatus.DECLINED;
        loanApplicationService.updateStatus(execution.getProcessInstanceId(), outcome);
    }
}
