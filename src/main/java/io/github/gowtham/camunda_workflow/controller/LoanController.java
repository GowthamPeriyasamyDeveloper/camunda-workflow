package io.github.gowtham.camunda_workflow.controller;

import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/loan")
public class LoanController
{
    private final RuntimeService runtimeService;

    public LoanController(RuntimeService runtimeService)
    {
        this.runtimeService = runtimeService;
    }

    @PostMapping("/start")
    public String startProcess(@RequestParam String name)
    {
        runtimeService.startProcessInstanceByKey("loan-process", Map.of("name", name));
        return "Process Started";
    }

    //curl -X POST "http://localhost:8080/api/loan/enterprise/start?applicantName=Siva"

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
