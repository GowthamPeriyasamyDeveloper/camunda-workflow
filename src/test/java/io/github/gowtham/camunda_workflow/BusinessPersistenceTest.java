package io.github.gowtham.camunda_workflow;

import io.github.gowtham.camunda_workflow.controller.ExpenseController;
import io.github.gowtham.camunda_workflow.domain.ExpenseClaim;
import io.github.gowtham.camunda_workflow.domain.ExpenseStatus;
import io.github.gowtham.camunda_workflow.domain.LoanApplication;
import io.github.gowtham.camunda_workflow.domain.LoanStatus;
import io.github.gowtham.camunda_workflow.dto.ExpenseRequest;
import io.github.gowtham.camunda_workflow.repository.ExpenseClaimRepository;
import io.github.gowtham.camunda_workflow.repository.LoanApplicationRepository;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.camunda.bpm.engine.task.Task;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that the business records (loan applications, expense claims) are
 * persisted and kept in step with the workflow state.
 */
@SpringBootTest
@ActiveProfiles("test")
class BusinessPersistenceTest {

    @Autowired private RuntimeService runtimeService;
    @Autowired private TaskService taskService;
    @Autowired private LoanApplicationRepository loanRepository;
    @Autowired private ExpenseClaimRepository expenseRepository;
    @Autowired private ExpenseController expenseController;

    @Test
    @DisplayName("Enterprise loan: record is created with a score and its status matches the outcome")
    void loanApplicationIsPersistedAndKeptInStep() {
        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                "loan-approval-enterprise", Map.of("applicantName", "Ravi"));

        LoanApplication loan = loanRepository.findByProcessInstanceId(instance.getId()).orElseThrow();
        assertThat(loan.getApplicantName()).isEqualTo("Ravi");
        assertThat(loan.getCreditScore()).isNotNull();

        if (loan.getCreditScore() > 600) {
            // Awaiting the underwriter decision.
            assertThat(loan.getStatus()).isEqualTo(LoanStatus.UNDER_REVIEW);

            Task review = taskService.createTaskQuery()
                    .processInstanceId(instance.getId()).singleResult();
            taskService.complete(review.getId(), Map.of("approved", true));

            LoanApplication reloaded = loanRepository.findByProcessInstanceId(instance.getId()).orElseThrow();
            assertThat(reloaded.getStatus()).isEqualTo(LoanStatus.APPROVED);
        } else {
            // Auto-declined on a low score.
            assertThat(loan.getStatus()).isEqualTo(LoanStatus.DECLINED);
        }
    }

    @Test
    @DisplayName("Expense: claim is persisted and advances SUBMITTED -> UNDER_REVIEW -> APPROVED")
    void expenseClaimAdvancesWithTheWorkflow() {
        String employee = "Meena-" + UUID.randomUUID();

        // Amount > 5000 routes the second approval to the Director.
        expenseController.startExpenseProcess(new ExpenseRequest(employee, 7500d));

        ExpenseClaim claim = expenseRepository.findAll().stream()
                .filter(c -> employee.equals(c.getEmployeeName()))
                .findFirst().orElseThrow();
        String processInstanceId = claim.getProcessInstanceId();
        assertThat(claim.getStatus()).isEqualTo(ExpenseStatus.SUBMITTED);

        completeTask(processInstanceId, "managerApproval");
        assertThat(reload(processInstanceId).getStatus()).isEqualTo(ExpenseStatus.UNDER_REVIEW);

        completeTask(processInstanceId, "directorApproval");
        assertThat(reload(processInstanceId).getStatus()).isEqualTo(ExpenseStatus.APPROVED);
    }

    private void completeTask(String processInstanceId, String taskDefinitionKey) {
        Task task = taskService.createTaskQuery()
                .processInstanceId(processInstanceId)
                .taskDefinitionKey(taskDefinitionKey)
                .singleResult();
        taskService.complete(task.getId());
    }

    private ExpenseClaim reload(String processInstanceId) {
        return expenseRepository.findByProcessInstanceId(processInstanceId).orElseThrow();
    }
}
