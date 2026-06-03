package com.todo.task.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.todo.task.dto.TaskRequest;
import com.todo.task.security.JwtFilter.UserPrincipal;
import com.todo.task.service.TaskService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tasks")
public class TaskControler {
    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<?> saveTask(@Valid @RequestBody TaskRequest request,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.replace("Bearer ", "");
        return ResponseEntity.ok(taskService.saveTask(request, token));
    }

    @GetMapping()
    public ResponseEntity<?> getTasks() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        return ResponseEntity.ok(taskService.findAllByUserId(principal.userId()));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<?> updateTask(@Valid @RequestBody TaskRequest request, @PathVariable UUID taskId) {
        return ResponseEntity.ok(taskService.saveTask(request, taskId));
    }

    @PatchMapping("/{taskId}/complete")
    public ResponseEntity<?> saveTask(@PathVariable UUID taskId,
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        taskService.completeTask(taskId, token);
        return ResponseEntity.ok("Task set completed successfully");
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<?> deleteTask(@PathVariable UUID taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.ok("Task Deleted successfully");
    }

}
