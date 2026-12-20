package com.example.taskflow;

import com.example.taskflow.model.Priority;
import com.example.taskflow.model.Task;
import com.example.taskflow.repository.TaskRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class SampleDataLoader implements CommandLineRunner {

    private final TaskRepository repository;

    public SampleDataLoader(TaskRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {

        if (repository.count() > 0) {
            return;
        }

        createTask(
                "Renew car insurance",
                "",
                Priority.HIGH,
                LocalDate.now().minusDays(2),
                false
        );

        createTask(
                "Book dentist appointment",
                "Ask about the Thursday slots.",
                Priority.HIGH,
                LocalDate.now().plusDays(1),
                false
        );

        createTask(
                "Plan weekend trip",
                "Pick a route and check the weather.",
                Priority.MEDIUM,
                LocalDate.now().plusDays(5),
                false
        );

        createTask(
                "Read two chapters",
                "",
                Priority.LOW,
                null,
                true
        );
    }

    private void createTask(String title, String notes,
                            Priority priority, LocalDate dueDate,
                            boolean completed) {

        Task task = new Task();

        task.setTitle(title);
        task.setNotes(notes);
        task.setPriority(priority);
        task.setDueDate(dueDate);
        task.setCompleted(completed);

        repository.save(task);
    }
}