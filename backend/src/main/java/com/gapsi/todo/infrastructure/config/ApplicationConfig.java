package com.gapsi.todo.infrastructure.config;

import com.gapsi.todo.domain.port.IdGenerator;
import java.time.Clock;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

	@Bean
	public Clock clock(@Value("${app.timezone:America/Mexico_City}") String timezone) {
		return Clock.system(ZoneId.of(timezone));
	}

	@Bean
	public IdGenerator idGenerator() {
		return () -> UUID.randomUUID().toString();
	}
}
