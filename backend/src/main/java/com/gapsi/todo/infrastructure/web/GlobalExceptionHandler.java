package com.gapsi.todo.infrastructure.web;

import com.gapsi.todo.domain.exception.TaskNotFoundException;
import com.gapsi.todo.infrastructure.persistence.PersistenceException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(TaskNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleTaskNotFound(
		TaskNotFoundException exception,
		HttpServletRequest request
	) {
		LOGGER.warn("Task not found: {}", exception.getMessage());
		return buildResponse(
			HttpStatus.NOT_FOUND,
			exception.getMessage(),
			request.getRequestURI(),
			null
		);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidationErrors(
		MethodArgumentNotValidException exception,
		HttpServletRequest request
	) {
		Map<String, String> fieldErrors = new LinkedHashMap<>();
		for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
			fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
		}
		LOGGER.warn("Validation failed for request to {}", request.getRequestURI());
		return buildResponse(
			HttpStatus.BAD_REQUEST,
			"Validation failed",
			request.getRequestURI(),
			fieldErrors
		);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleMalformedJson(
		HttpMessageNotReadableException exception,
		HttpServletRequest request
	) {
		LOGGER.warn("Malformed JSON request to {}", request.getRequestURI());
		return buildResponse(
			HttpStatus.BAD_REQUEST,
			"Malformed JSON request",
			request.getRequestURI(),
			null
		);
	}

	@ExceptionHandler(PersistenceException.class)
	public ResponseEntity<ApiErrorResponse> handlePersistenceException(
		PersistenceException exception,
		HttpServletRequest request
	) {
		LOGGER.error("Persistence error while processing request to {}", request.getRequestURI(), exception);
		return buildResponse(
			HttpStatus.SERVICE_UNAVAILABLE,
			"Storage service temporarily unavailable",
			request.getRequestURI(),
			null
		);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiErrorResponse> handleIllegalArgument(
		IllegalArgumentException exception,
		HttpServletRequest request
	) {
		LOGGER.warn("Invalid argument for request to {}: {}", request.getRequestURI(), exception.getMessage());
		return buildResponse(
			HttpStatus.BAD_REQUEST,
			exception.getMessage(),
			request.getRequestURI(),
			null
		);
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleNoResourceFound(
		NoResourceFoundException exception,
		HttpServletRequest request
	) {
		LOGGER.warn("Resource not found for request to {}", request.getRequestURI());
		return buildResponse(
			HttpStatus.NOT_FOUND,
			"Resource not found",
			request.getRequestURI(),
			null
		);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleUnexpectedException(
		Exception exception,
		HttpServletRequest request
	) {
		LOGGER.error("Unexpected error while processing request to {}", request.getRequestURI(), exception);
		return buildResponse(
			HttpStatus.INTERNAL_SERVER_ERROR,
			"An unexpected error occurred",
			request.getRequestURI(),
			null
		);
	}

	private ResponseEntity<ApiErrorResponse> buildResponse(
		HttpStatus status,
		String message,
		String path,
		Map<String, String> fieldErrors
	) {
		ApiErrorResponse body = new ApiErrorResponse(
			Instant.now(),
			status.value(),
			status.getReasonPhrase(),
			message,
			path,
			fieldErrors
		);
		return ResponseEntity.status(status).body(body);
	}
}
