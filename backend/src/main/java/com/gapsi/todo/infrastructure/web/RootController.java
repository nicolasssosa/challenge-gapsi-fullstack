package com.gapsi.todo.infrastructure.web;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RootController {

	@GetMapping("/")
	public Map<String, Object> getApiInfo() {
		return Map.of(
			"service", "todo-backend",
			"status", "UP",
			"endpoints", Map.of(
				"tasks", "/api/v1/tasks",
				"health", "/actuator/health"
			)
		);
	}
}
