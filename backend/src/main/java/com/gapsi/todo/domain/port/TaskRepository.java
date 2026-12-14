package com.gapsi.todo.domain.port;

import com.gapsi.todo.domain.model.Task;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {

	Task save(Task task);

	Optional<Task> findById(String id);

	List<Task> findAllOrderByCreatedAtDesc();

	boolean existsById(String id);

	void deleteById(String id);
}
