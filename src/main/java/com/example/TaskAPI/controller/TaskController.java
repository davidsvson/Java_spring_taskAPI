package com.example.TaskAPI.controller;

import com.example.TaskAPI.exception.TaskNotFoundException;
import com.example.TaskAPI.model.Task;
import com.example.TaskAPI.repository.TaskRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
public class TaskController {
    private final TaskRepository repository;

    // Konstruktorinjektion gör beroendet tydligt och säkert redan vid uppstart.
    // Det minskar risken för null-fel och gör klassen lättare att testa.
    public TaskController(TaskRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/tasks")
    public List<Task> getAllTasks() {
        return repository.findAll();
    }

    @PostMapping("/tasks")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Task> addTask(@Valid @RequestBody Task task) {
        // @Valid stoppar ogiltig data tidigt så att fel inte sprids till repository-lagret.
        repository.save(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }


    @DeleteMapping("/tasks/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTask(@PathVariable int id) {
        Task task = repository.findById(id);


        if (task == null) {
                        // Vi kastar domänspecifikt fel för att ge konsekvent 404-svar via central felhantering.
            throw new TaskNotFoundException("Task not found: " + id);
        }

        repository.delete(id);
        return ResponseEntity.noContent().build();
    }


    @PatchMapping("/tasks/{id}")
    public ResponseEntity<Task> patchTask(@PathVariable int id, @RequestBody Task updates) {
        Task task = repository.findById(id);

        if (task == null) {
            return ResponseEntity.notFound().build();
        }

        if (updates.getName() != null) {
            // PATCH ska bara ändra fält som faktiskt skickas in.
            task.setName(updates.getName());
        }

        if (updates.getDone() != null) {
            task.setDone(updates.getDone());
        }

        return ResponseEntity.ok(task);
    }

}
