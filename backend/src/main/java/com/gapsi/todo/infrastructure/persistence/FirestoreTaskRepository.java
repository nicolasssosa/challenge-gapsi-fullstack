package com.gapsi.todo.infrastructure.persistence;

import com.gapsi.todo.domain.model.Task;
import com.gapsi.todo.domain.port.TaskRepository;
import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "app.storage.type", havingValue = "firestore")
public class FirestoreTaskRepository implements TaskRepository {

	private static final String FIELD_ID = "id";
	private static final String FIELD_TITLE = "title";
	private static final String FIELD_DESCRIPTION = "description";
	private static final String FIELD_COMPLETED = "completed";
	private static final String FIELD_CREATED_AT = "createdAt";

	private final Firestore firestore;
	private final String collectionName;

	public FirestoreTaskRepository(
		Firestore firestore,
		@Value("${app.firestore.collection:tasks}") String collectionName
	) {
		this.firestore = firestore;
		this.collectionName = collectionName;
	}

	@Override
	public Task save(Task task) {
		DocumentReference document = collection().document(task.getId());
		Map<String, Object> data = new LinkedHashMap<>();
		data.put(FIELD_ID, task.getId());
		data.put(FIELD_TITLE, task.getTitle());
		data.put(FIELD_DESCRIPTION, task.getDescription());
		data.put(FIELD_COMPLETED, task.isCompleted());
		data.put(FIELD_CREATED_AT, toTimestamp(task.getCreatedAt()));
		await(document.set(data));
		return task;
	}

	@Override
	public Optional<Task> findById(String id) {
		DocumentSnapshot snapshot = await(collection().document(id).get());
		if (!snapshot.exists()) {
			return Optional.empty();
		}
		return Optional.of(toTask(snapshot));
	}

	@Override
	public List<Task> findAllOrderByCreatedAtDesc() {
		QuerySnapshot snapshot = await(collection()
			.orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING)
			.get());
		return snapshot.getDocuments()
			.stream()
			.map(this::toTask)
			.toList();
	}

	@Override
	public boolean existsById(String id) {
		DocumentSnapshot snapshot = await(collection().document(id).get());
		return snapshot.exists();
	}

	@Override
	public void deleteById(String id) {
		await(collection().document(id).delete());
	}

	private CollectionReference collection() {
		return firestore.collection(collectionName);
	}

	private Task toTask(DocumentSnapshot snapshot) {
		Timestamp createdAt = snapshot.getTimestamp(FIELD_CREATED_AT);
		if (createdAt == null) {
			throw new PersistenceException("Document is missing createdAt field: " + snapshot.getId(), null);
		}
		String description = Optional.ofNullable(snapshot.getString(FIELD_DESCRIPTION)).orElse("");
		return Task.reconstitute(
			snapshot.getString(FIELD_ID),
			snapshot.getString(FIELD_TITLE),
			description,
			Boolean.TRUE.equals(snapshot.getBoolean(FIELD_COMPLETED)),
			Instant.ofEpochSecond(createdAt.getSeconds(), createdAt.getNanos())
		);
	}

	private static Timestamp toTimestamp(Instant instant) {
		return Timestamp.ofTimeSecondsAndNanos(instant.getEpochSecond(), instant.getNano());
	}

	private static <T> T await(ApiFuture<T> future) {
		try {
			return future.get();
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new PersistenceException("Interrupted while accessing Firestore", exception);
		} catch (ExecutionException exception) {
			throw new PersistenceException("Firestore operation failed: " + exception.getMessage(), exception);
		}
	}
}
