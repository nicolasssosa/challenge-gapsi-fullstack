package com.gapsi.todo.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.gapsi.todo.domain.model.Task;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryTaskRepositoryTest {

	private InMemoryTaskRepository repository;

	@BeforeEach
	void setUp() {
		repository = new InMemoryTaskRepository();
	}

	@Test
	void shouldSaveAndFindById() {
		Task task = Task.create("task-1", "Buy milk", "Two liters", Instant.parse("2026-01-15T10:30:00Z"));

		Task saved = repository.save(task);

		assertThat(saved).isEqualTo(task);
		assertThat(repository.findById("task-1")).contains(task);
	}

	@Test
	void shouldReturnEmptyWhenTaskNotFound() {
		assertThat(repository.findById("missing")).isEmpty();
	}

	@Test
	void shouldFindAllOrderedByCreatedAtDesc() {
		Task oldest = Task.create("task-1", "Oldest", "First", Instant.parse("2026-01-15T10:00:00Z"));
		Task newest = Task.create("task-3", "Newest", "Third", Instant.parse("2026-01-15T12:00:00Z"));
		Task middle = Task.create("task-2", "Middle", "Second", Instant.parse("2026-01-15T11:00:00Z"));
		repository.save(oldest);
		repository.save(newest);
		repository.save(middle);

		List<Task> result = repository.findAllOrderByCreatedAtDesc();

		assertThat(result).containsExactly(newest, middle, oldest);
	}

	@Test
	void shouldCheckExistenceAndDeleteById() {
		Task task = Task.create("task-1", "Buy milk", "Two liters", Instant.parse("2026-01-15T10:30:00Z"));
		repository.save(task);

		assertThat(repository.existsById("task-1")).isTrue();

		repository.deleteById("task-1");

		assertThat(repository.existsById("task-1")).isFalse();
		assertThat(repository.findById("task-1")).isEmpty();
	}

	@Test
	void shouldOverwriteExistingTaskOnSave() {
		Instant createdAt = Instant.parse("2026-01-15T10:30:00Z");
		Task task = Task.create("task-1", "Buy milk", "Two liters", createdAt);
		repository.save(task);

		Task completed = task.withCompleted(true);
		repository.save(completed);

		assertThat(repository.findById("task-1")).contains(completed);
		assertThat(repository.findAllOrderByCreatedAtDesc()).containsExactly(completed);
	}
}
