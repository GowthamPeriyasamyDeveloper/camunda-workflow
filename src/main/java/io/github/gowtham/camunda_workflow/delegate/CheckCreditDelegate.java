package io.github.gowtham.camunda_workflow.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("checkCreditDelegate")
public class CheckCreditDelegate implements JavaDelegate
{
    @Override
    public void execute(DelegateExecution execution) throws Exception
    {
        int score = (int) (Math.random() * 800);
        execution.setVariable("creditScore", score);
        System.out.println("Credit Check Complete. Score: " + score);
    }
}