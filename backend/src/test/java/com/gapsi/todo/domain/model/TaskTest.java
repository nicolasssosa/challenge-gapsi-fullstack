package com.gapsi.todo.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gapsi.todo.domain.exception.TaskNotFoundException;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class TaskTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-15T10:30:00Z");

	@Test
	void shouldCreatePendingTaskWithTrimmedFields() {
		Task task = Task.create("  task-1  ", "  Buy milk  ", "  Two liters  ", CREATED_AT);

		assertThat(task.getId()).isEqualTo("task-1");
		assertThat(task.getTitle()).isEqualTo("Buy milk");
		assertThat(task.getDescription()).isEqualTo("Two liters");
		assertThat(task.isCompleted()).isFalse();
		assertThat(task.getCreatedAt()).isEqualTo(CREATED_AT);
	}

	@Test
	void shouldRejectBlankId() {
		assertThatThrownBy(() -> Task.create("   ", "Title", "Description", CREATED_AT))
			.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void shouldRejectBlankTitle() {
		assertThatThrownBy(() -> Task.create("task-1", "   ", "Description", CREATED_AT))
			.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void shouldAllowNullOrBlankDescriptionAndNormalizeToEmpty() {
		Task nullDescription = Task.create("task-1", "Title", null, CREATED_AT);
		Task blankDescription = Task.create("task-2", "Title", "   ", CREATED_AT);

		assertThat(nullDescription.getDescription()).isEmpty();
		assertThat(blankDescription.getDescription()).isEmpty();
	}

	@Test
	void shouldRejectNullCreatedAt() {
		assertThatThrownBy(() -> Task.create("task-1", "Title", "Description", null))
			.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void shouldMarkTaskAsCompletedWithoutMutatingOriginal() {
		Task pending = Task.create("task-1", "Buy milk", "Two liters", CREATED_AT);

		Task completed = pending.markCompleted();

		assertThat(pending.isCompleted()).isFalse();
		assertThat(completed.isCompleted()).isTrue();
		assertThat(completed.getId()).isEqualTo(pending.getId());
		assertThat(completed.getTitle()).isEqualTo(pending.getTitle());
		assertThat(completed.getDescription()).isEqualTo(pending.getDescription());
		assertThat(completed.getCreatedAt()).isEqualTo(pending.getCreatedAt());
	}

	@Test
	void shouldUpdateCompletionStatusWithCompletedFlag() {
		Task task = Task.create("task-1", "Buy milk", "Two liters", CREATED_AT);

		Task completed = task.withCompleted(true);
		Task pendingAgain = completed.withCompleted(false);

		assertThat(task.isCompleted()).isFalse();
		assertThat(completed.isCompleted()).isTrue();
		assertThat(pendingAgain.isCompleted()).isFalse();
		assertThat(pendingAgain).isEqualTo(task);
	}

	@Test
	void shouldReconstituteExistingTaskWithGivenStatus() {
		Task task = Task.reconstitute(
			"  task-9  ",
			"  Pay bills  ",
			"  Electricity  ",
			true,
			CREATED_AT
		);

		assertThat(task.getId()).isEqualTo("task-9");
		assertThat(task.getTitle()).isEqualTo("Pay bills");
		assertThat(task.getDescription()).isEqualTo("Electricity");
		assertThat(task.isCompleted()).isTrue();
		assertThat(task.getCreatedAt()).isEqualTo(CREATED_AT);
	}

	@Test
	void shouldExposeTaskIdInTaskNotFoundException() {
		TaskNotFoundException exception = new TaskNotFoundException("task-42");

		assertThat(exception.getTaskId()).isEqualTo("task-42");
		assertThat(exception.getMessage()).isEqualTo("Task not found with id: task-42");
	}
}
