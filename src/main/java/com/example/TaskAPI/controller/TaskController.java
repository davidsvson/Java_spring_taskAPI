package com.example.TaskAPI.controller;

import com.example.TaskAPI.model.Task;
import com.example.TaskAPI.repository.TaskRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TaskController {
    private TaskRepository repository;

    // När spring skapar ett object av TaskController ( som den gör eftersom vi har @Restkontroller anotationen)
    // så kommer spring använda denna konstruktor. Eftersom vi säger att konstruktorn ska ta in ett TaskRepsoitory objekt
    // så kommer spring använda det Taskrepository objekt som den skapat åt oss
    public TaskController(TaskRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/tasks")
    public List<Task> getAllTasks() {
        return repository.findAll();
    }

    @PostMapping("/tasks")
    public String addTask(@RequestBody Task task) {
        repository.save(task);
        return "Task added";
    }


    @DeleteMapping("/tasks/{id}")
    public String deleteTask(@PathVariable int id) {
        repository.delete(id);
        return "Task deleted";
    }


    @PatchMapping("/tasks/{id}")
    public String patchTask(@PathVariable int id, @RequestBody Task updates) {
        Task task = repository.findById(id);

        if (task == null) {
            return "Task not found";
        }

        if (updates.getName() != null) {
            task.setName(updates.getName());
        }

        if (updates.getDone() != null) {
            task.setDone(updates.getDone());
        }

        return "task updated";
    }




}
