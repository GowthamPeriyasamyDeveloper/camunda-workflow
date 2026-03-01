package io.github.gowtham.camunda_workflow.listener;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.ExecutionListener;
import org.springframework.stereotype.Component;

@Component("processStartListener")
public class ProcessStartListener implements ExecutionListener
{
    @Override
    public void notify(DelegateExecution execution)
    {
        System.out.println("Processing Loan for Business Key: " + execution.getProcessBusinessKey());
    }
}