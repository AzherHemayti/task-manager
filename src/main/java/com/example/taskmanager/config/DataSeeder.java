package com.example.taskmanager.config;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.repository.TaskRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

// Runs automatically on startup to insert sample tasks (so the API isn't empty on first run)
@Component
public class DataSeeder implements CommandLineRunner {

    private final TaskRepository taskRepository;

    public DataSeeder(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void run(String... args) {
        taskRepository.save(new Task(null, "Spring Boot seekhein", "Basics complete karein: DI, JPA, REST", false, LocalDate.now().plusDays(3)));
        taskRepository.save(new Task(null, "Project ka README likhein", "Setup instructions add karein", false, LocalDate.now().plusDays(1)));
        taskRepository.save(new Task(null, "Postman se test karein", "Sare CRUD endpoints check karein", true, LocalDate.now().minusDays(1)));
    }
}
