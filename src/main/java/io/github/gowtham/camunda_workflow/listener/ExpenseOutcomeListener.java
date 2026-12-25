package io.github.gowtham.camunda_workflow.listener;

import io.github.gowtham.camunda_workflow.domain.ExpenseStatus;
import io.github.gowtham.camunda_workflow.service.ExpenseClaimService;
import org.camunda.bpm.engine.delegate.DelegateTask;
import org.camunda.bpm.engine.delegate.TaskListener;
import org.springframework.stereotype.Component;

/**
 * Advances the {@link io.github.gowtham.camunda_workflow.domain.ExpenseClaim}
 * status as approval tasks complete:
 *   managerApproval -> UNDER_REVIEW,
 *   financeApproval / directorApproval -> APPROVED.
 */
@Component("expenseOutcomeListener")
public class ExpenseOutcomeListener implements TaskListener {

    private final ExpenseClaimService expenseClaimService;

    public ExpenseOutcomeListener(ExpenseClaimService expenseClaimService) {
        this.expenseClaimService = expenseClaimService;
    }

    @Override
    public void notify(DelegateTask delegateTask) {
        String processInstanceId = delegateTask.getProcessInstanceId();
        switch (delegateTask.getTaskDefinitionKey()) {
            case "managerApproval" ->
                    expenseClaimService.updateStatus(processInstanceId, ExpenseStatus.UNDER_REVIEW);
            case "financeApproval", "directorApproval" ->
                    expenseClaimService.updateStatus(processInstanceId, ExpenseStatus.APPROVED);
            default -> { /* no business-status change for other tasks */ }
        }
    }
}
