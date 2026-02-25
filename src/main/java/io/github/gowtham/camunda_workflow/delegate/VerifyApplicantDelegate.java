package io.github.gowtham.camunda_workflow.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("verifyApplicantDelegate")
public class VerifyApplicantDelegate implements JavaDelegate
{
    @Override
    public void execute(DelegateExecution execution)
    {
        String applicant = (String) execution.getVariable("name");
        System.out.println("Verifying applicant: " + applicant);
        execution.setVariable("approved", true);
    }
}
