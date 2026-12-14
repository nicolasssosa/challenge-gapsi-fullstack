package com.gapsi.todo.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gapsi.todo.application.dto.CreateTaskRequest;
import com.gapsi.todo.application.dto.TaskResponse;
import com.gapsi.todo.application.dto.UpdateTaskStatusRequest;
import com.gapsi.todo.application.mapper.TaskMapper;
import com.gapsi.todo.domain.exception.TaskNotFoundException;
import com.gapsi.todo.domain.model.Task;
import com.gapsi.todo.domain.port.IdGenerator;
import com.gapsi.todo.domain.port.TaskRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

	private static final Instant NOW = Instant.parse("2026-03-09T14:05:00Z");

	@Mock
	private TaskRepository taskRepository;

	@Mock
	private IdGenerator idGenerator;

	private TaskMapper taskMapper;
	private TaskServiceImpl taskService;

	@BeforeEach
	void setUp() {
		Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
		taskMapper = new TaskMapper(clock);
		taskService = new TaskServiceImpl(taskRepository, idGenerator, clock, taskMapper);
	}

	@Test
	void shouldListTasksOrderedByCreatedAtDesc() {
		Task newer = Task.reconstitute("2", "Newer", "Recent task", false, NOW);
		Task older = Task.reconstitute("1", "Older", "Old task", true, NOW.minusSeconds(3600));
		when(taskRepository.findAllOrderByCreatedAtDesc()).thenReturn(List.of(newer, older));

		List<TaskResponse> responses = taskService.listTasks();

		assertThat(responses).hasSize(2);
		assertThat(responses.get(0).id()).isEqualTo("2");
		assertThat(responses.get(1).id()).isEqualTo("1");
	}

	@Test
	void shouldGetTaskById() {
		Task task = Task.reconstitute("task-1", "Title", "Description", false, NOW);
		when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));

		TaskResponse response = taskService.getTask("task-1");

		assertThat(response.id()).isEqualTo("task-1");
		assertThat(response.title()).isEqualTo("Title");
		assertThat(response.description()).isEqualTo("Description");
		assertThat(response.completed()).isFalse();
		assertThat(response.createdDate()).isEqualTo("09-mar-26");
		assertThat(response.createdTime()).isEqualTo("14:05");
		assertThat(response.createdAt()).isEqualTo(NOW);
	}

	@Test
	void shouldThrowTaskNotFoundExceptionWhenGettingMissingTask() {
		when(taskRepository.findById("missing")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> taskService.getTask("missing"))
			.isInstanceOf(TaskNotFoundException.class)
			.hasMessage("Task not found with id: missing");
	}

	@Test
	void shouldCreateTaskWithGeneratedIdAndCurrentTimestamp() {
		CreateTaskRequest request = new CreateTaskRequest("New task", "Some description");
		when(idGenerator.generate()).thenReturn("generated-id");
		when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

		TaskResponse response = taskService.createTask(request);

		assertThat(response.id()).isEqualTo("generated-id");
		assertThat(response.title()).isEqualTo("New task");
		assertThat(response.description()).isEqualTo("Some description");
		assertThat(response.completed()).isFalse();
		assertThat(response.createdAt()).isEqualTo(NOW);
		verify(taskRepository).save(Task.create("generated-id", "New task", "Some description", NOW));
	}

	@Test
	void shouldUpdateTaskCompletionStatus() {
		Task task = Task.reconstitute("task-1", "Title", "Description", false, NOW);
		when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));
		when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

		TaskResponse response = taskService.updateTaskStatus("task-1", new UpdateTaskStatusRequest(true));

		assertThat(response.id()).isEqualTo("task-1");
		assertThat(response.completed()).isTrue();
		verify(taskRepository).save(task.withCompleted(true));
	}

	@Test
	void shouldThrowTaskNotFoundExceptionWhenUpdatingMissingTask() {
		when(taskRepository.findById("missing")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> taskService.updateTaskStatus("missing", new UpdateTaskStatusRequest(true)))
			.isInstanceOf(TaskNotFoundException.class)
			.hasMessage("Task not found with id: missing");
		verify(taskRepository, never()).save(any(Task.class));
	}

	@Test
	void shouldDeleteExistingTask() {
		when(taskRepository.existsById("task-1")).thenReturn(true);

		taskService.deleteTask("task-1");

		verify(taskRepository).deleteById("task-1");
	}

	@Test
	void shouldThrowTaskNotFoundExceptionWhenDeletingMissingTask() {
		when(taskRepository.existsById("missing")).thenReturn(false);

		assertThatThrownBy(() -> taskService.deleteTask("missing"))
			.isInstanceOf(TaskNotFoundException.class)
			.hasMessage("Task not found with id: missing");
		verify(taskRepository, never()).deleteById("missing");
	}
}
