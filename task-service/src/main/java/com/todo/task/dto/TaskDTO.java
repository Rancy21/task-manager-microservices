package com.todo.task.dto;

import java.util.UUID;

public record TaskDTO(UUID id, String title, String description) {

}
