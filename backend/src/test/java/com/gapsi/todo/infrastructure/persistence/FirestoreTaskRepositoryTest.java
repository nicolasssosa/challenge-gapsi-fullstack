package com.gapsi.todo.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gapsi.todo.domain.model.Task;
import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteResult;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FirestoreTaskRepositoryTest {

	private static final String COLLECTION_NAME = "tasks";
	private static final String TASK_ID = "task-1";
	private static final Instant CREATED_AT = Instant.parse("2026-01-15T10:30:00Z");

	@Mock
	private Firestore firestore;

	@Mock
	private CollectionReference collectionReference;

	@Mock
	private DocumentReference documentReference;

	@Mock
	private ApiFuture<WriteResult> writeFuture;

	@Mock
	private ApiFuture<DocumentSnapshot> documentFuture;

	@Mock
	private DocumentSnapshot documentSnapshot;

	@Mock
	private Query query;

	@Mock
	private ApiFuture<QuerySnapshot> queryFuture;

	@Mock
	private QuerySnapshot querySnapshot;

	@Mock
	private QueryDocumentSnapshot queryDocumentSnapshot;

	@Mock
	private QueryDocumentSnapshot secondQueryDocumentSnapshot;

	@Mock
	private WriteResult writeResult;

	private FirestoreTaskRepository repository;

	@BeforeEach
	void setUp() {
		repository = new FirestoreTaskRepository(firestore, COLLECTION_NAME);
	}

	@Test
	void shouldSaveTask() throws Exception {
		Task task = Task.reconstitute(TASK_ID, "Buy milk", "Two liters", true, CREATED_AT);
		when(firestore.collection(COLLECTION_NAME)).thenReturn(collectionReference);
		when(collectionReference.document(TASK_ID)).thenReturn(documentReference);
		when(documentReference.set(anyMap())).thenReturn(writeFuture);
		when(writeFuture.get()).thenReturn(writeResult);

		Task saved = repository.save(task);

		assertThat(saved).isEqualTo(task);
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
		verify(documentReference).set(captor.capture());
		Map<String, Object> data = captor.getValue();
		assertThat(data.get("id")).isEqualTo(TASK_ID);
		assertThat(data.get("title")).isEqualTo("Buy milk");
		assertThat(data.get("description")).isEqualTo("Two liters");
		assertThat(data.get("completed")).isEqualTo(true);
		assertThat(data.get("createdAt")).isEqualTo(Timestamp.ofTimeSecondsAndNanos(
			CREATED_AT.getEpochSecond(),
			CREATED_AT.getNano()
		));
	}

	@Test
	void shouldReturnTaskWhenDocumentExists() throws Exception {
		when(firestore.collection(COLLECTION_NAME)).thenReturn(collectionReference);
		when(collectionReference.document(TASK_ID)).thenReturn(documentReference);
		when(documentReference.get()).thenReturn(documentFuture);
		when(documentFuture.get()).thenReturn(documentSnapshot);
		when(documentSnapshot.exists()).thenReturn(true);
		stubSnapshot(documentSnapshot, TASK_ID, "Buy milk", "Two liters", true, CREATED_AT);

		Optional<Task> result = repository.findById(TASK_ID);

		assertThat(result).contains(
			Task.reconstitute(TASK_ID, "Buy milk", "Two liters", true, CREATED_AT)
		);
	}

	@Test
	void shouldReturnEmptyWhenDocumentDoesNotExist() throws Exception {
		when(firestore.collection(COLLECTION_NAME)).thenReturn(collectionReference);
		when(collectionReference.document(TASK_ID)).thenReturn(documentReference);
		when(documentReference.get()).thenReturn(documentFuture);
		when(documentFuture.get()).thenReturn(documentSnapshot);
		when(documentSnapshot.exists()).thenReturn(false);

		Optional<Task> result = repository.findById(TASK_ID);

		assertThat(result).isEmpty();
	}

	@Test
	void shouldFindAllOrderedByCreatedAtDescending() throws Exception {
		Instant older = Instant.parse("2026-01-14T08:00:00Z");
		when(firestore.collection(COLLECTION_NAME)).thenReturn(collectionReference);
		when(collectionReference.orderBy("createdAt", Query.Direction.DESCENDING)).thenReturn(query);
		when(query.get()).thenReturn(queryFuture);
		when(queryFuture.get()).thenReturn(querySnapshot);
		List<QueryDocumentSnapshot> documents = new ArrayList<>();
		documents.add(queryDocumentSnapshot);
		documents.add(secondQueryDocumentSnapshot);
		when(querySnapshot.getDocuments()).thenReturn(documents);
		stubSnapshot(queryDocumentSnapshot, "task-1", "Buy milk", "Two liters", false, CREATED_AT);
		stubSnapshot(secondQueryDocumentSnapshot, "task-2", "Walk dog", "At night", true, older);

		List<Task> result = repository.findAllOrderByCreatedAtDesc();

		assertThat(result).containsExactly(
			Task.reconstitute("task-1", "Buy milk", "Two liters", false, CREATED_AT),
			Task.reconstitute("task-2", "Walk dog", "At night", true, older)
		);
		verify(collectionReference).orderBy("createdAt", Query.Direction.DESCENDING);
	}

	@Test
	void shouldReturnTrueWhenDocumentExists() throws Exception {
		when(firestore.collection(COLLECTION_NAME)).thenReturn(collectionReference);
		when(collectionReference.document(TASK_ID)).thenReturn(documentReference);
		when(documentReference.get()).thenReturn(documentFuture);
		when(documentFuture.get()).thenReturn(documentSnapshot);
		when(documentSnapshot.exists()).thenReturn(true);

		assertThat(repository.existsById(TASK_ID)).isTrue();
	}

	@Test
	void shouldReturnFalseWhenDocumentDoesNotExist() throws Exception {
		when(firestore.collection(COLLECTION_NAME)).thenReturn(collectionReference);
		when(collectionReference.document(TASK_ID)).thenReturn(documentReference);
		when(documentReference.get()).thenReturn(documentFuture);
		when(documentFuture.get()).thenReturn(documentSnapshot);
		when(documentSnapshot.exists()).thenReturn(false);

		assertThat(repository.existsById(TASK_ID)).isFalse();
	}

	@Test
	void shouldDeleteDocumentById() throws Exception {
		when(firestore.collection(COLLECTION_NAME)).thenReturn(collectionReference);
		when(collectionReference.document(TASK_ID)).thenReturn(documentReference);
		when(documentReference.delete()).thenReturn(writeFuture);
		when(writeFuture.get()).thenReturn(writeResult);

		repository.deleteById(TASK_ID);

		verify(documentReference).delete();
		verify(writeFuture).get();
	}

	@Test
	void shouldWrapExecutionExceptionInPersistenceException() throws Exception {
		when(firestore.collection(COLLECTION_NAME)).thenReturn(collectionReference);
		when(collectionReference.document(TASK_ID)).thenReturn(documentReference);
		when(documentReference.get()).thenReturn(documentFuture);
		when(documentFuture.get()).thenThrow(new ExecutionException("firestore failure", new RuntimeException("boom")));

		assertThatThrownBy(() -> repository.findById(TASK_ID))
			.isInstanceOf(PersistenceException.class)
			.hasMessageContaining("firestore failure")
			.hasCauseInstanceOf(ExecutionException.class);
	}

	@Test
	void shouldWrapInterruptedWhileSaving() throws Exception {
		Task task = Task.create(TASK_ID, "Buy milk", "Two liters", CREATED_AT);
		when(firestore.collection(COLLECTION_NAME)).thenReturn(collectionReference);
		when(collectionReference.document(TASK_ID)).thenReturn(documentReference);
		when(documentReference.set(anyMap())).thenReturn(writeFuture);
		when(writeFuture.get()).thenThrow(new InterruptedException("interrupted"));

		assertThatThrownBy(() -> repository.save(task))
			.isInstanceOf(PersistenceException.class)
			.hasCauseInstanceOf(InterruptedException.class);
		assertThat(Thread.currentThread().isInterrupted()).isTrue();
		Thread.interrupted();
	}

	private void stubSnapshot(
		DocumentSnapshot snapshot,
		String id,
		String title,
		String description,
		boolean completed,
		Instant createdAt
	) {
		when(snapshot.getString("id")).thenReturn(id);
		when(snapshot.getString("title")).thenReturn(title);
		when(snapshot.getString("description")).thenReturn(description);
		when(snapshot.getBoolean("completed")).thenReturn(completed);
		when(snapshot.getTimestamp("createdAt")).thenReturn(Timestamp.ofTimeSecondsAndNanos(
			createdAt.getEpochSecond(),
			createdAt.getNano()
		));
	}
}
