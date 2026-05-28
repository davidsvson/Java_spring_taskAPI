package com.example.TaskAPI.exception;

public class TaskNotFoundException extends RuntimeException {

    // Eget undantag gör att controller-koden blir renare och fel kan mappas centralt till rätt HTTP-status.
    public TaskNotFoundException(String message) {
        super(message);
    }
}
