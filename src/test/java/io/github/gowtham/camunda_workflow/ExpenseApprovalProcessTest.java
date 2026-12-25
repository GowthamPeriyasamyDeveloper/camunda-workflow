package io.github.gowtham.camunda_workflow;

import org.camunda.bpm.engine.ProcessEngine;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.camunda.bpm.engine.test.assertions.bpmn.AbstractAssertions.init;
import static org.camunda.bpm.engine.test.assertions.bpmn.AbstractAssertions.reset;
import static org.camunda.bpm.engine.test.assertions.bpmn.BpmnAwareTests.assertThat;
import static org.camunda.bpm.engine.test.assertions.bpmn.BpmnAwareTests.complete;
import static org.camunda.bpm.engine.test.assertions.bpmn.BpmnAwareTests.task;
import static org.camunda.bpm.engine.test.assertions.bpmn.BpmnAwareTests.withVariables;

/**
 * Verifies the amount-based routing of the expense approval process:
 * amounts over 5000 must reach the Director, the rest the Finance team.
 */
@SpringBootTest
@ActiveProfiles("test")
class ExpenseApprovalProcessTest {

    private static final String PROCESS_KEY = "expense-approval-process";

    @Autowired
    private ProcessEngine processEngine;

    @Autowired
    private RuntimeService runtimeService;

    @BeforeEach
    void setUp() {
        init(processEngine);
    }

    @AfterEach
    void tearDown() {
        reset();
    }

    @Test
    @DisplayName("Amount > 5000 routes to Director approval and completes")
    void highAmountRoutesToDirector() {
        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                PROCESS_KEY, withVariables("employeeName", "Alice", "amount", 7500d));

        assertThat(instance).isWaitingAt("managerApproval");
        complete(task(instance));

        // 7500 > 5000 -> Director branch (default flow leads to Finance).
        assertThat(instance).isWaitingAt("directorApproval");
        complete(task(instance));

        assertThat(instance).isEnded().hasPassed("EndEvent_Approved");
    }

    @Test
    @DisplayName("Amount <= 5000 routes to Finance approval and completes")
    void lowAmountRoutesToFinance() {
        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                PROCESS_KEY, withVariables("employeeName", "Bob", "amount", 3000d));

        assertThat(instance).isWaitingAt("managerApproval");
        complete(task(instance));

        // 3000 <= 5000 -> default flow -> Finance branch.
        assertThat(instance).isWaitingAt("financeApproval");
        complete(task(instance));

        assertThat(instance).isEnded().hasPassed("EndEvent_Approved");
    }
}
