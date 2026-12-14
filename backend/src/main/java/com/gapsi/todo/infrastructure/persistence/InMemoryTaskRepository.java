package com.gapsi.todo.infrastructure.persistence;

import com.gapsi.todo.domain.model.Task;
import com.gapsi.todo.domain.port.TaskRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "app.storage.type", havingValue = "in-memory", matchIfMissing = true)
public class InMemoryTaskRepository implements TaskRepository {

	private final Map<String, Task> tasks = new ConcurrentHashMap<>();

	@Override
	public Task save(Task task) {
		tasks.put(task.getId(), task);
		return task;
	}

	@Override
	public Optional<Task> findById(String id) {
		return Optional.ofNullable(tasks.get(id));
	}

	@Override
	public List<Task> findAllOrderByCreatedAtDesc() {
		return tasks.values()
			.stream()
			.sorted(Comparator.comparing(Task::getCreatedAt).reversed())
			.toList();
	}

	@Override
	public boolean existsById(String id) {
		return tasks.containsKey(id);
	}

	@Override
	public void deleteById(String id) {
		tasks.remove(id);
	}
}
