package com.gapsi.todo.application.mapper;

import com.gapsi.todo.application.dto.TaskResponse;
import com.gapsi.todo.domain.model.Task;
import java.time.Clock;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

	private static final DateTimeFormatter DATE_FORMATTER =
		DateTimeFormatter.ofPattern("dd-MMM-yy", Locale.ENGLISH);
	private static final DateTimeFormatter TIME_FORMATTER =
		DateTimeFormatter.ofPattern("HH:mm");

	private final Clock clock;

	public TaskMapper(Clock clock) {
		this.clock = clock;
	}

	public TaskResponse toResponse(Task task) {
		ZonedDateTime createdAt = task.getCreatedAt().atZone(clock.getZone());
		String createdDate = DATE_FORMATTER.format(createdAt).toLowerCase(Locale.ROOT);
		String createdTime = TIME_FORMATTER.format(createdAt);
		return new TaskResponse(
			task.getId(),
			task.getTitle(),
			task.getDescription(),
			task.isCompleted(),
			createdDate,
			createdTime,
			task.getCreatedAt()
		);
	}
}
