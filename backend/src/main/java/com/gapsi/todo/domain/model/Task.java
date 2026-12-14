package com.gapsi.todo.domain.model;

import java.time.Instant;
import java.util.Objects;

public final class Task {

	private final String id;
	private final String title;
	private final String description;
	private final boolean completed;
	private final Instant createdAt;

	private Task(String id, String title, String description, boolean completed, Instant createdAt) {
		this.id = id;
		this.title = title;
		this.description = description;
		this.completed = completed;
		this.createdAt = createdAt;
	}

	public static Task create(String id, String title, String description, Instant createdAt) {
		return build(id, title, description, false, createdAt);
	}

	public static Task reconstitute(String id, String title, String description, boolean completed, Instant createdAt) {
		return build(id, title, description, completed, createdAt);
	}

	public Task markCompleted() {
		return withCompleted(true);
	}

	public Task withCompleted(boolean completed) {
		return build(id, title, description, completed, createdAt);
	}

	private static Task build(String id, String title, String description, boolean completed, Instant createdAt) {
		String normalizedId = requireText(id, "id");
		String normalizedTitle = requireText(title, "title");
		String normalizedDescription = normalizeOptionalText(description);
		if (createdAt == null) {
			throw new IllegalArgumentException("createdAt must not be null");
		}
		return new Task(normalizedId, normalizedTitle, normalizedDescription, completed, createdAt);
	}

	private static String requireText(String value, String field) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(field + " must not be blank");
		}
		return value.trim();
	}

	private static String normalizeOptionalText(String value) {
		return value == null || value.isBlank() ? "" : value.trim();
	}

	public String getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public boolean isCompleted() {
		return completed;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Task task)) {
			return false;
		}
		return completed == task.completed
			&& id.equals(task.id)
			&& title.equals(task.title)
			&& description.equals(task.description)
			&& createdAt.equals(task.createdAt);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, title, description, completed, createdAt);
	}

	@Override
	public String toString() {
		return "Task{"
			+ "id='" + id + '\''
			+ ", title='" + title + '\''
			+ ", description='" + description + '\''
			+ ", completed=" + completed
			+ ", createdAt=" + createdAt
			+ '}';
	}
}
