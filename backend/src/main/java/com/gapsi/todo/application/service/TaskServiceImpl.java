package com.gapsi.todo.application.service;

import com.gapsi.todo.application.dto.CreateTaskRequest;
import com.gapsi.todo.application.dto.TaskResponse;
import com.gapsi.todo.application.dto.UpdateTaskStatusRequest;
import com.gapsi.todo.application.mapper.TaskMapper;
import com.gapsi.todo.domain.exception.TaskNotFoundException;
import com.gapsi.todo.domain.model.Task;
import com.gapsi.todo.domain.port.IdGenerator;
import com.gapsi.todo.domain.port.TaskRepository;
import java.time.Clock;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TaskServiceImpl implements TaskService {

	private static final Logger LOGGER = LoggerFactory.getLogger(TaskServiceImpl.class);

	private final TaskRepository taskRepository;
	private final IdGenerator idGenerator;
	private final Clock clock;
	private final TaskMapper taskMapper;

	public TaskServiceImpl(
		TaskRepository taskRepository,
		IdGenerator idGenerator,
		Clock clock,
		TaskMapper taskMapper
	) {
		this.taskRepository = taskRepository;
		this.idGenerator = idGenerator;
		this.clock = clock;
		this.taskMapper = taskMapper;
	}

	@Override
	public List<TaskResponse> listTasks() {
		return taskRepository.findAllOrderByCreatedAtDesc()
			.stream()
			.map(taskMapper::toResponse)
			.toList();
	}

	@Override
	public TaskResponse getTask(String id) {
		Task task = findTaskOrThrow(id);
		return taskMapper.toResponse(task);
	}

	@Override
	public TaskResponse createTask(CreateTaskRequest request) {
		Task task = Task.create(
			idGenerator.generate(),
			request.title(),
			request.description(),
			clock.instant()
		);
		Task saved = taskRepository.save(task);
		LOGGER.info("Created task with id {}", saved.getId());
		return taskMapper.toResponse(saved);
	}

	@Override
	public TaskResponse updateTaskStatus(String id, UpdateTaskStatusRequest request) {
		Task task = findTaskOrThrow(id);
		Task updated = taskRepository.save(task.withCompleted(request.completed()));
		LOGGER.info("Updated completion status for task with id {}", updated.getId());
		return taskMapper.toResponse(updated);
	}

	@Override
	public void deleteTask(String id) {
		if (!taskRepository.existsById(id)) {
			throw new TaskNotFoundException(id);
		}
		taskRepository.deleteById(id);
		LOGGER.info("Deleted task with id {}", id);
	}

	private Task findTaskOrThrow(String id) {
		return taskRepository.findById(id)
			.orElseThrow(() -> new TaskNotFoundException(id));
	}
}
