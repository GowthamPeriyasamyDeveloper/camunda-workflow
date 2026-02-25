package io.github.gowtham.camunda_workflow.controller;

import org.camunda.bpm.engine.RuntimeService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/loan")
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
}
