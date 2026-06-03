package com.todo.task.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.todo.task.dto.TaskDTO;
import com.todo.task.dto.TaskRequest;
import com.todo.task.exception.TaskNotFoundException;
import com.todo.task.model.Task;
import com.todo.task.repository.TaskRepository;
import com.todo.task.security.JwtFilter.UserPrincipal;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {
    private final TaskRepository repository;
    private final NotificationClient notificationClient;

    public boolean deleteTask(UUID taskId) {
        var task = getTask(taskId);
        repository.delete(task);
        return true;
    }

    public void completeTask(UUID taskId, String jwtToken) {
        var task = getTask(taskId);
        task.setCompleted(true);

        repository.save(task);

        // Send notification
        try {
            notificationClient.sendNotfications("Task completed: " + task.getTitle(), jwtToken);
        } catch (Exception e) {
            log.warn("Completion notification failed but task updated");
        }
    }

    public Task getTask(UUID taskId) {
        return repository.findById(taskId).orElseThrow(() -> new TaskNotFoundException("Task not found"));
    }

    public List<Task> findAllByUserId(UUID userId) {
        return repository.findAllByUserId(userId);
    }

    public TaskDTO saveTask(TaskRequest request, String jwtToken) {
        var principal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        var task = new Task();
        task.setDescription(request.description());
        task.setTitle(request.title());
        task.setUserId(principal.userId());

        var savedTask = repository.save(task);

        try {
            notificationClient.sendNotfications("Task created: " + savedTask.getTitle(), jwtToken);
        } catch (Exception e) {
            log.warn("Notification failed but task saved");
        }

        return new TaskDTO(savedTask.getId(), savedTask.getTitle(), savedTask.getDescription());
    }

    public TaskDTO saveTask(TaskRequest request, UUID taskId) {
        var task = getTask(taskId);
        task.setDescription(request.description());
        task.setTitle(request.title());

        var savedTask = repository.save(task);

        return new TaskDTO(savedTask.getId(), savedTask.getTitle(), savedTask.getDescription());
    }

}
