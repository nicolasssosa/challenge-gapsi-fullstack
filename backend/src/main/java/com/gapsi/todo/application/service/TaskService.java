package com.gapsi.todo.application.service;

import com.gapsi.todo.application.dto.CreateTaskRequest;
import com.gapsi.todo.application.dto.TaskResponse;
import com.gapsi.todo.application.dto.UpdateTaskStatusRequest;
import java.util.List;

public interface TaskService {

	List<TaskResponse> listTasks();

	TaskResponse getTask(String id);

	TaskResponse createTask(CreateTaskRequest request);

	TaskResponse updateTaskStatus(String id, UpdateTaskStatusRequest request);

	void deleteTask(String id);
}
