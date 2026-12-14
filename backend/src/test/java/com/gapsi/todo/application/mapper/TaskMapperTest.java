package com.gapsi.todo.application.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.gapsi.todo.application.dto.TaskResponse;
import com.gapsi.todo.domain.model.Task;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class TaskMapperTest {

	@Test
	void shouldMapTaskToResponseWithFormattedDateAndTime() {
		Clock clock = Clock.fixed(Instant.parse("2026-03-09T14:05:00Z"), ZoneOffset.UTC);
		TaskMapper mapper = new TaskMapper(clock);
		Task task = Task.reconstitute(
			"task-1",
			"Prepare report",
			"Quarterly report draft",
			true,
			Instant.parse("2026-03-09T14:05:00Z")
		);

		TaskResponse response = mapper.toResponse(task);

		assertThat(response.id()).isEqualTo("task-1");
		assertThat(response.title()).isEqualTo("Prepare report");
		assertThat(response.description()).isEqualTo("Quarterly report draft");
		assertThat(response.completed()).isTrue();
		assertThat(response.createdAt()).isEqualTo(Instant.parse("2026-03-09T14:05:00Z"));
		assertThat(response.createdDate()).isEqualTo("09-mar-26");
		assertThat(response.createdTime()).isEqualTo("14:05");
	}

	@Test
	void shouldFormatDecemberDateAndTime() {
		Clock clock = Clock.fixed(Instant.parse("2026-12-14T08:30:00Z"), ZoneOffset.UTC);
		TaskMapper mapper = new TaskMapper(clock);
		Task task = Task.reconstitute(
			"task-2",
			"Wrap up year",
			"Close pending items",
			false,
			Instant.parse("2026-12-14T08:30:00Z")
		);

		TaskResponse response = mapper.toResponse(task);

		assertThat(response.createdDate()).isEqualTo("14-dec-26");
		assertThat(response.createdTime()).isEqualTo("08:30");
	}
}
