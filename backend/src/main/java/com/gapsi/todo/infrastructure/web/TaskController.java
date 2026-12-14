package com.gapsi.todo.infrastructure.web;

import com.gapsi.todo.application.dto.CreateTaskRequest;
import com.gapsi.todo.application.dto.TaskResponse;
import com.gapsi.todo.application.dto.UpdateTaskStatusRequest;
import com.gapsi.todo.application.service.TaskService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

	private final TaskService taskService;

	public TaskController(TaskService taskService) {
		this.taskService = taskService;
	}

	@GetMapping
	public List<TaskResponse> listTasks() {
		return taskService.listTasks();
	}

	@GetMapping("/{id}")
	public TaskResponse getTask(@PathVariable String id) {
		return taskService.getTask(id);
	}

	@PostMapping
	public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request) {
		TaskResponse created = taskService.createTask(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
			.path("/{id}")
			.buildAndExpand(created.id())
			.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PatchMapping("/{id}/status")
	public TaskResponse updateTaskStatus(
		@PathVariable String id,
		@Valid @RequestBody UpdateTaskStatusRequest request
	) {
		return taskService.updateTaskStatus(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTask(@PathVariable String id) {
		taskService.deleteTask(id);
		return ResponseEntity.noContent().build();
	}
}
