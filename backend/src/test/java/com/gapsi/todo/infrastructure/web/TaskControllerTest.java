package com.gapsi.todo.infrastructure.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gapsi.todo.application.dto.CreateTaskRequest;
import com.gapsi.todo.application.dto.TaskResponse;
import com.gapsi.todo.application.dto.UpdateTaskStatusRequest;
import com.gapsi.todo.application.service.TaskService;
import com.gapsi.todo.domain.exception.TaskNotFoundException;
import com.gapsi.todo.infrastructure.persistence.PersistenceException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-15T10:30:00Z");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockitoBean
	private TaskService taskService;

	@Test
	void shouldListTasks() throws Exception {
		TaskResponse response = taskResponse("task-1", "Buy milk", false);
		when(taskService.listTasks()).thenReturn(List.of(response));

		mockMvc.perform(get("/api/v1/tasks"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value("task-1"))
			.andExpect(jsonPath("$[0].title").value("Buy milk"))
			.andExpect(jsonPath("$[0].description").value("Two liters"))
			.andExpect(jsonPath("$[0].completed").value(false))
			.andExpect(jsonPath("$[0].createdDate").value("15-jan-26"))
			.andExpect(jsonPath("$[0].createdTime").value("10:30"))
			.andExpect(jsonPath("$[0].createdAt").value("2026-01-15T10:30:00Z"));
	}

	@Test
	void shouldGetTaskById() throws Exception {
		when(taskService.getTask("task-1")).thenReturn(taskResponse("task-1", "Buy milk", false));

		mockMvc.perform(get("/api/v1/tasks/task-1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value("task-1"))
			.andExpect(jsonPath("$.title").value("Buy milk"));
	}

	@Test
	void shouldReturnNotFoundWhenTaskDoesNotExist() throws Exception {
		when(taskService.getTask("missing")).thenThrow(new TaskNotFoundException("missing"));

		mockMvc.perform(get("/api/v1/tasks/missing"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404))
			.andExpect(jsonPath("$.error").value("Not Found"))
			.andExpect(jsonPath("$.message").value("Task not found with id: missing"))
			.andExpect(jsonPath("$.path").value("/api/v1/tasks/missing"))
			.andExpect(jsonPath("$.timestamp").exists());
	}

	@Test
	void shouldCreateTask() throws Exception {
		CreateTaskRequest request = new CreateTaskRequest("Buy milk", "Two liters");
		when(taskService.createTask(any(CreateTaskRequest.class)))
			.thenReturn(taskResponse("task-1", "Buy milk", false));

		mockMvc.perform(post("/api/v1/tasks")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isCreated())
			.andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/v1/tasks/task-1")))
			.andExpect(jsonPath("$.id").value("task-1"))
			.andExpect(jsonPath("$.title").value("Buy milk"))
			.andExpect(jsonPath("$.description").value("Two liters"))
			.andExpect(jsonPath("$.completed").value(false));
	}

	@Test
	void shouldCreateTaskWithEmptyDescription() throws Exception {
		CreateTaskRequest request = new CreateTaskRequest("Buy milk", "");
		when(taskService.createTask(any(CreateTaskRequest.class)))
			.thenReturn(taskResponse("task-1", "Buy milk", false));

		mockMvc.perform(post("/api/v1/tasks")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value("task-1"))
			.andExpect(jsonPath("$.title").value("Buy milk"));
	}

	@Test
	void shouldCreateTaskWithOmittedDescription() throws Exception {
		when(taskService.createTask(any(CreateTaskRequest.class)))
			.thenReturn(taskResponse("task-1", "Buy milk", false));

		mockMvc.perform(post("/api/v1/tasks")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"Buy milk\"}"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value("task-1"))
			.andExpect(jsonPath("$.title").value("Buy milk"));
	}

	@Test
	void shouldReturnBadRequestWhenCreateTaskPayloadIsInvalid() throws Exception {
		CreateTaskRequest request = new CreateTaskRequest("  ", "");

		mockMvc.perform(post("/api/v1/tasks")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.error").value("Bad Request"))
			.andExpect(jsonPath("$.fieldErrors.title").value("Title is required"))
			.andExpect(jsonPath("$.fieldErrors.description").doesNotExist())
			.andExpect(jsonPath("$.path").value("/api/v1/tasks"));
	}

	@Test
	void shouldReturnBadRequestWhenCreateTaskJsonIsMalformed() throws Exception {
		mockMvc.perform(post("/api/v1/tasks")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{not-valid-json"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.message").value("Malformed JSON request"));
	}

	@Test
	void shouldUpdateTaskStatus() throws Exception {
		UpdateTaskStatusRequest request = new UpdateTaskStatusRequest(true);
		when(taskService.updateTaskStatus(eq("task-1"), any(UpdateTaskStatusRequest.class)))
			.thenReturn(taskResponse("task-1", "Buy milk", true));

		mockMvc.perform(patch("/api/v1/tasks/task-1/status")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value("task-1"))
			.andExpect(jsonPath("$.completed").value(true));
	}

	@Test
	void shouldReturnBadRequestWhenUpdateStatusCompletedIsNull() throws Exception {
		mockMvc.perform(patch("/api/v1/tasks/task-1/status")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.fieldErrors.completed").value("Completed status is required"));
	}

	@Test
	void shouldReturnNotFoundWhenUpdatingMissingTaskStatus() throws Exception {
		when(taskService.updateTaskStatus(eq("missing"), any(UpdateTaskStatusRequest.class)))
			.thenThrow(new TaskNotFoundException("missing"));

		mockMvc.perform(patch("/api/v1/tasks/missing/status")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"completed\":true}"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404))
			.andExpect(jsonPath("$.message").value("Task not found with id: missing"));
	}

	@Test
	void shouldDeleteTask() throws Exception {
		mockMvc.perform(delete("/api/v1/tasks/task-1"))
			.andExpect(status().isNoContent());

		verify(taskService).deleteTask("task-1");
	}

	@Test
	void shouldReturnNotFoundWhenDeletingMissingTask() throws Exception {
		doThrow(new TaskNotFoundException("missing")).when(taskService).deleteTask("missing");

		mockMvc.perform(delete("/api/v1/tasks/missing"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404))
			.andExpect(jsonPath("$.message").value("Task not found with id: missing"));
	}

	@Test
	void shouldReturnServiceUnavailableOnPersistenceException() throws Exception {
		when(taskService.listTasks()).thenThrow(new PersistenceException("firestore down", new RuntimeException("boom")));

		mockMvc.perform(get("/api/v1/tasks"))
			.andExpect(status().isServiceUnavailable())
			.andExpect(jsonPath("$.status").value(503))
			.andExpect(jsonPath("$.error").value("Service Unavailable"))
			.andExpect(jsonPath("$.message").value("Storage service temporarily unavailable"))
			.andExpect(jsonPath("$.path").value("/api/v1/tasks"));
	}

	@Test
	void shouldReturnInternalServerErrorOnUnexpectedException() throws Exception {
		when(taskService.listTasks()).thenThrow(new RuntimeException("database exploded"));

		mockMvc.perform(get("/api/v1/tasks"))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.status").value(500))
			.andExpect(jsonPath("$.error").value("Internal Server Error"))
			.andExpect(jsonPath("$.message").value("An unexpected error occurred"))
			.andExpect(jsonPath("$.path").value("/api/v1/tasks"));
	}

	private TaskResponse taskResponse(String id, String title, boolean completed) {
		return new TaskResponse(
			id,
			title,
			"Two liters",
			completed,
			"15-jan-26",
			"10:30",
			CREATED_AT
		);
	}
}
