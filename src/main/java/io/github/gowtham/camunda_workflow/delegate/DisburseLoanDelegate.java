package io.github.gowtham.camunda_workflow.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("disburseLoanDelegate")
public class DisburseLoanDelegate implements JavaDelegate
{
    @Override
    public void execute(DelegateExecution execution)
    {
        System.out.println("Loan disbursed!");
    }
}
