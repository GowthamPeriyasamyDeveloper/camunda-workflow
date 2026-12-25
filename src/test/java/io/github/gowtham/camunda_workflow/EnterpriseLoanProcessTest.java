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
import static org.camunda.bpm.engine.test.assertions.bpmn.BpmnAwareTests.historyService;
import static org.camunda.bpm.engine.test.assertions.bpmn.BpmnAwareTests.task;
import static org.camunda.bpm.engine.test.assertions.bpmn.BpmnAwareTests.withVariables;

/**
 * Verifies the enterprise loan process. CheckCreditDelegate assigns a random
 * score (0-800), so these tests assert that the routing is always consistent
 * with whatever score was generated:
 *   score  > 600 -> manual review, then an approval leads to "Loan Approved"
 *   score <= 600 -> automatic decline ("Loan Declined")
 */
@SpringBootTest
@ActiveProfiles("test")
class EnterpriseLoanProcessTest {

    private static final String PROCESS_KEY = "loan-approval-enterprise";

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
    @DisplayName("Credit check runs and routing matches the generated score")
    void routingIsConsistentWithGeneratedScore() {
        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                PROCESS_KEY, withVariables("applicantName", "Siva"));

        assertThat(instance).hasPassed("Activity_CheckCredit");

        int score = readCreditScore(instance);
        org.assertj.core.api.Assertions.assertThat(score).isBetween(0, 800);

        if (score > 600) {
            // High score -> wait for a human underwriter, then approve to the end.
            assertThat(instance).isWaitingAt("Activity_ReviewLoan");
            complete(task("Activity_ReviewLoan", instance), withVariables("approved", true));
            assertThat(instance).hasPassed("EndEvent_Approved").isEnded();
        } else {
            // Low score -> auto-declined without any user task.
            assertThat(instance).hasPassed("EndEvent_Declined").isEnded();
        }
    }

    private int readCreditScore(ProcessInstance instance) {
        Object value = historyService()
                .createHistoricVariableInstanceQuery()
                .processInstanceId(instance.getId())
                .variableName("creditScore")
                .singleResult()
                .getValue();
        return ((Number) value).intValue();
    }
}
