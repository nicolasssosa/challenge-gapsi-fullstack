package com.gapsi.todo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the TODO backend service.
 */
@SpringBootApplication
public class TodoBackendApplication {

	/**
	 * Bootstraps the Spring application context.
	 *
	 * @param args command-line arguments passed at startup
	 */
	public static void main(String[] args) {
		SpringApplication.run(TodoBackendApplication.class, args);
	}

}
