package com.example.taskflow.controller;

import com.example.taskflow.model.Priority;
import com.example.taskflow.model.Task;
import com.example.taskflow.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String index(
            @RequestParam(defaultValue = "all") String filter,
            Model model) {

        populateModel(model, filter);
        model.addAttribute("task", new Task());

        return "index";
    }

    @PostMapping("/tasks")
    public String addTask(
            @Valid @ModelAttribute("task") Task task,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            populateModel(model, "all");
            return "index";
        }

        task.setId(null);
        task.setCompleted(false);
        service.save(task);

        return "redirect:/";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editTask(@PathVariable Long id,
                           Model model) {

        model.addAttribute("task", service.findById(id));
        model.addAttribute("priorities", Priority.values());

        return "edit";
    }

    @PostMapping("/tasks/{id}/edit")
    public String updateTask(
            @PathVariable Long id,
            @Valid @ModelAttribute("task") Task task,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            task.setId(id);
            model.addAttribute("priorities", Priority.values());
            return "edit";
        }

        Task existing = service.findById(id);

        existing.setTitle(task.getTitle());
        existing.setNotes(task.getNotes());
        existing.setPriority(task.getPriority());
        existing.setDueDate(task.getDueDate());

        service.save(existing);

        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/toggle")
    public String toggleTask(@PathVariable Long id) {

        service.toggleCompleted(id);

        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id) {

        service.delete(id);

        return "redirect:/";
    }

    private void populateModel(Model model, String filter) {

        List<Task> allTasks = service.findAll();

        List<Task> filteredTasks = switch (filter) {
            case "todo" -> allTasks.stream()
                    .filter(t -> !t.isCompleted()).toList();

            case "done" -> allTasks.stream()
                    .filter(Task::isCompleted).toList();

            default -> allTasks;
        };

        model.addAttribute("tasks", filteredTasks);
        model.addAttribute("filter", filter);
        model.addAttribute("priorities", Priority.values());

        model.addAttribute("allCount", allTasks.size());

        model.addAttribute("todoCount", allTasks.stream()
                .filter(t -> !t.isCompleted()).count());

        model.addAttribute("doneCount", allTasks.stream()
                .filter(Task::isCompleted).count());
    }
}