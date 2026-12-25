package io.github.gowtham.camunda_workflow.controller;

import io.github.gowtham.camunda_workflow.dto.TaskDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.task.Task;
import org.camunda.bpm.engine.task.TaskQuery;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * REST layer for driving Camunda user tasks without the Camunda Tasklist UI:
 * list open tasks, inspect their variables, claim them, and complete them.
 */
@Tag(name = "Tasks", description = "List and complete Camunda user tasks over REST")
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * List open user tasks, newest first. Optionally filter by the process
     * instance that created them.
     *
     * Example: GET /api/tasks
     *          GET /api/tasks?processInstanceId=abc-123
     */
    @Operation(summary = "List open user tasks (optionally filtered by process instance)")
    @GetMapping
    public List<TaskDto> list(@RequestParam(required = false) String processInstanceId) {
        TaskQuery query = taskService.createTaskQuery().orderByTaskCreateTime().desc();
        if (processInstanceId != null && !processInstanceId.isBlank()) {
            query.processInstanceId(processInstanceId);
        }
        return query.list().stream().map(TaskDto::from).toList();
    }

    /** Fetch a single task. Returns 404 if it does not exist (or is already completed). */
    @Operation(summary = "Fetch a single task (404 if missing or completed)")
    @GetMapping("/{id}")
    public TaskDto get(@PathVariable String id) {
        return TaskDto.from(requireTask(id));
    }

    /** Current process variables visible to the given task. */
    @Operation(summary = "Process variables visible to the task")
    @GetMapping("/{id}/variables")
    public Map<String, Object> variables(@PathVariable String id) {
        requireTask(id);
        return taskService.getVariables(id);
    }

    /**
     * Complete a task, optionally setting process variables that drive the
     * next gateway (e.g. {"approved": true}).
     *
     * Example: POST /api/tasks/{id}/complete
     *          body: { "approved": true }
     */
    @Operation(summary = "Complete a task, optionally setting variables (e.g. approved=true)")
    @PostMapping("/{id}/complete")
    public String complete(@PathVariable String id,
                           @RequestBody(required = false) Map<String, Object> variables) {
        requireTask(id);
        taskService.complete(id, variables == null ? Collections.emptyMap() : variables);
        return "Task completed: " + id;
    }

    /** Assign a task to a user. Example: POST /api/tasks/{id}/claim?userId=demo */
    @Operation(summary = "Assign a task to a user")
    @PostMapping("/{id}/claim")
    public String claim(@PathVariable String id, @RequestParam String userId) {
        requireTask(id);
        taskService.claim(id, userId);
        return "Task " + id + " claimed by " + userId;
    }

    private Task requireTask(String id) {
        Task task = taskService.createTaskQuery().taskId(id).singleResult();
        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No open task with id " + id);
        }
        return task;
    }
}
