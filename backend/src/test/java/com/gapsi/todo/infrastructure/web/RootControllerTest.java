package com.gapsi.todo.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RootController.class)
@Import(GlobalExceptionHandler.class)
class RootControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldReturnApiInfo() throws Exception {
		mockMvc.perform(get("/"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.service").value("todo-backend"))
			.andExpect(jsonPath("$.status").value("UP"))
			.andExpect(jsonPath("$.endpoints.tasks").value("/api/v1/tasks"))
			.andExpect(jsonPath("$.endpoints.health").value("/actuator/health"));
	}

	@Test
	void shouldReturnNotFoundForUnknownRoute() throws Exception {
		mockMvc.perform(get("/unknown-route"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404))
			.andExpect(jsonPath("$.error").value("Not Found"))
			.andExpect(jsonPath("$.message").value("Resource not found"))
			.andExpect(jsonPath("$.path").value("/unknown-route"));
	}
}
