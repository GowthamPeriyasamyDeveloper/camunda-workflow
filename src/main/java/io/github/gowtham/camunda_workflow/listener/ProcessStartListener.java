package io.github.gowtham.camunda_workflow.listener;

import io.github.gowtham.camunda_workflow.service.LoanApplicationService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.ExecutionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Fires when an enterprise loan process instance starts and creates the
 * matching {@link io.github.gowtham.camunda_workflow.domain.LoanApplication}
 * business record.
 */
@Component("processStartListener")
public class ProcessStartListener implements ExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(ProcessStartListener.class);

    private final LoanApplicationService loanApplicationService;

    public ProcessStartListener(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    @Override
    public void notify(DelegateExecution execution) {
        Object applicantName = execution.getVariable("applicantName");
        String name = applicantName != null ? applicantName.toString() : execution.getProcessBusinessKey();

        loanApplicationService.create(name, execution.getProcessInstanceId());
        log.info("Created loan application record for '{}' (process {})", name, execution.getProcessInstanceId());
    }
}
