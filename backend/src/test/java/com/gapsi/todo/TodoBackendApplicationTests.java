package com.gapsi.todo;

import com.gapsi.todo.domain.port.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class TodoBackendApplicationTests {

	@MockitoBean
	private TaskRepository taskRepository;

	@Test
	void contextLoads() {
	}

}
