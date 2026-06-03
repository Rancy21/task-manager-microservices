package com.todo.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record ValidationRequest(@NotBlank String token) {

}
