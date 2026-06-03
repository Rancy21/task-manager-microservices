package com.todo.task.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.todo.task.model.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {
    @Query("From Task t where t.isCompleted = false and t.userId = ?1")
    List<Task> findAllByUserId(UUID userId);
}
