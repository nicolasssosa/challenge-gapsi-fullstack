package com.gapsi.todo.application.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(
	@NotNull(message = "Completed status is required")
	Boolean completed
) {
}
