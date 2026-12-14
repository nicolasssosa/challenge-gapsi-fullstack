package com.gapsi.todo.infrastructure.persistence;

public class PersistenceException extends RuntimeException {

	public PersistenceException(String message, Throwable cause) {
		super(message, cause);
	}
}
