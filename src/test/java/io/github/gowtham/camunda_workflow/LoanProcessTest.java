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
 * Verifies the basic loan process: the VerifyApplicantDelegate runs
 * automatically, then a manager decision routes to disbursal or rejection.
 */
@SpringBootTest
@ActiveProfiles("test")
class LoanProcessTest {

    private static final String PROCESS_KEY = "loan-process";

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
    @DisplayName("Verify delegate runs, manager approves -> loan disbursed")
    void approvedLoanIsDisbursed() {
        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                PROCESS_KEY, withVariables("name", "Jane Smith"));

        // Service task ran automatically and the token waits at the user task.
        assertThat(instance).hasPassed("verifyApplicant").isWaitingAt("managerApproval");

        complete(task(instance), withVariables("approved", true));

        assertThat(instance)
                .hasPassed("disburseLoan", "EndEvent_Approved")
                .isEnded();
    }

    @Test
    @DisplayName("Manager rejects -> process ends at the rejected end event")
    void rejectedLoanEndsAtRejection() {
        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                PROCESS_KEY, withVariables("name", "John Doe"));

        assertThat(instance).isWaitingAt("managerApproval");

        complete(task(instance), withVariables("approved", false));

        assertThat(instance)
                .hasPassed("EndEvent_Rejected")
                .hasNotPassed("disburseLoan")
                .isEnded();
    }
}
