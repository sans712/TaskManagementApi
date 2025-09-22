package com.example.taskmanagement.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class WelcomeController {
    
    @GetMapping("/")
    public Map<String, Object> welcome() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to Task Management API");
        response.put("version", "1.0.0");
        response.put("endpoints", Map.of(
            "GET /api/tasks", "Get all tasks",
            "POST /api/tasks", "Create a new task",
            "GET /api/tasks/{id}", "Get task by ID",
            "PUT /api/tasks/{id}", "Update task",
            "DELETE /api/tasks/{id}", "Delete task",
            "GET /api/tasks/status/{status}", "Get tasks by status",
            "GET /api/tasks/priority/{priority}", "Get tasks by priority",
            "GET /api/tasks/overdue", "Get overdue tasks",
            "GET /api/tasks/search?keyword={keyword}", "Search tasks",
            "GET /api/tasks/statistics", "Get task statistics"
        ));
        response.put("h2-console", "http://localhost:8081/h2-console");
        return response;
    }
}
