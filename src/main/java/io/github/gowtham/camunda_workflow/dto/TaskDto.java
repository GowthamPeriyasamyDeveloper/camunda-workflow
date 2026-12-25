package io.github.gowtham.camunda_workflow.dto;

import org.camunda.bpm.engine.task.Task;

import java.util.Date;

/**
 * Lightweight view of a Camunda user task, safe to serialize to JSON.
 */
public record TaskDto(
        String id,
        String name,
        String assignee,
        String processInstanceId,
        String processDefinitionId,
        String taskDefinitionKey,
        Date created
) {
    public static TaskDto from(Task task) {
        return new TaskDto(
                task.getId(),
                task.getName(),
                task.getAssignee(),
                task.getProcessInstanceId(),
                task.getProcessDefinitionId(),
                task.getTaskDefinitionKey(),
                task.getCreateTime()
        );
    }
}
