package com.gapsi.todo.application.dto;

import java.time.Instant;

public record TaskResponse(
	String id,
	String title,
	String description,
	boolean completed,
	String createdDate,
	String createdTime,
	Instant createdAt
) {
}
