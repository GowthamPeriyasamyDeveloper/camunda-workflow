package io.github.gowtham.camunda_workflow.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Loan process", description = "Start the basic and enterprise loan workflows")
@RestController
@RequestMapping("/api/loan")
public class LoanController
{
    private final RuntimeService runtimeService;

    public LoanController(RuntimeService runtimeService)
    {
        this.runtimeService = runtimeService;
    }

    @Operation(summary = "Start the basic loan process (not persisted)")
    @PostMapping("/start")
    public String startProcess(@RequestParam String name)
    {
        runtimeService.startProcessInstanceByKey("loan-process", Map.of("name", name));
        return "Process Started";
    }

    //curl -X POST "http://localhost:8080/api/loan/enterprise/start?applicantName=Siva"

    @Operation(summary = "Start the enterprise loan process (credit check + persisted record)")
    @PostMapping("enterprise/start")
    public String startLoanProcess(@RequestParam String applicantName)
    {
        // Start by Process Definition Key
        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                "loan-approval-enterprise", applicantName, // Business Key
                Map.of("applicantName", applicantName)
        );

        return "Process started! ID: " + instance.getId();
    }
}
