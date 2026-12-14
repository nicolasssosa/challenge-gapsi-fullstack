package com.gapsi.todo.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
	@NotBlank(message = "Title is required")
	@Size(max = 120, message = "Title must not exceed 120 characters")
	String title,

	@NotBlank(message = "Description is required")
	@Size(max = 500, message = "Description must not exceed 500 characters")
	String description
) {
}
