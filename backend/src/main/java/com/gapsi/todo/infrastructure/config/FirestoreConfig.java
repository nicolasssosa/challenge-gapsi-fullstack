package com.gapsi.todo.infrastructure.config;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "app.storage.type", havingValue = "firestore")
public class FirestoreConfig {

	@Bean(destroyMethod = "close")
	public Firestore firestore(@Value("${app.firestore.project-id:}") String projectId) {
		FirestoreOptions.Builder builder = FirestoreOptions.getDefaultInstance().toBuilder();
		if (projectId != null && !projectId.isBlank()) {
			builder.setProjectId(projectId);
		}
		return builder.build().getService();
	}
}
