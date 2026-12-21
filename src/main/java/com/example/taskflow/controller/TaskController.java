package com.example.taskflow.controller;

import com.example.taskflow.model.Priority;
import com.example.taskflow.model.Task;
import com.example.taskflow.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    // Get all tasks or filtered tasks
    @GetMapping
    public List<Task> getTasks(
            @RequestParam(defaultValue = "all") String filter) {

        List<Task> allTasks = service.findAll();

        return switch (filter) {
            case "todo" -> allTasks.stream()
                    .filter(t -> !t.isCompleted()).toList();

            case "done" -> allTasks.stream()
                    .filter(Task::isCompleted).toList();

            default -> allTasks;
        };
    }

    // Get a specific task
    @GetMapping("/{id}")
    public Task getTask(@PathVariable Long id) {
        return service.findById(id);
    }

    // Create a new task
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task addTask(@Valid @RequestBody Task task) {

        task.setId(null);
        task.setCompleted(false);

        service.save(task);

        return task;
    }

    // Update an existing task
    @PutMapping("/{id}")
    public Task updateTask(
            @PathVariable Long id,
            @Valid @RequestBody Task task) {

        Task existing = service.findById(id);

        existing.setTitle(task.getTitle());
        existing.setNotes(task.getNotes());
        existing.setPriority(task.getPriority());
        existing.setDueDate(task.getDueDate());

        service.save(existing);

        return existing;
    }

    // Toggle task completion
    @PatchMapping("/{id}/toggle")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void toggleTask(@PathVariable Long id) {

        service.toggleCompleted(id);
    }

    // Delete a task
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long id) {

        service.delete(id);
    }

    // Get task counts
    @GetMapping("/stats")
    public Map<String, Long> getStats() {

        List<Task> allTasks = service.findAll();

        return Map.of(
                "allCount", (long) allTasks.size(),
                "todoCount", allTasks.stream()
                        .filter(t -> !t.isCompleted()).count(),
                "doneCount", allTasks.stream()
                        .filter(Task::isCompleted).count()
        );
    }

    // Get available priorities
    @GetMapping("/priorities")
    public Priority[] getPriorities() {

        return Priority.values();
    }
}