package com.example.TaskAPI.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationsExceptions(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();

        for(FieldError error : e.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        return ResponseEntity.badRequest().body(errors);
    }



}


//1. post http-request skickas till /tasks
//2. spring routar requesten
//          public String addTask(@Valid @RequestBody Task task) {
//              repository.save(task);
//              return "Task added";
//          }
//          och innan metode körs:
//3. eftersom @Valid finns så kommer bodyn valideras mot de regler som finns i Task-klassen
//4. om valideringen failar -> kastas ett exception (MethodArgumentNotValidException)
//5. spring leta efter en metod som är annoterad med @ExceptionHandler för motsvarande klass
//6. vår exceptionhandler metod skapar och returnerar ett felmedenade
//7. Spring skickar tillbake det felmedelndet som svar på ursprungliga http-requesten