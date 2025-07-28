package com.minsait.onesait.notification.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.windowsazure.messaging.NotificationHubsException;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(value = { Exception.class })
	protected ResponseEntity<Object> handleConflict(Exception ex, WebRequest request) {
		log.error("Handling exception", ex);
		return ResponseEntity.status(500).body(RestException.builder().message(ex.getMessage()).status(500).build());
	}

	@ExceptionHandler(value = { RestException.class })
	protected ResponseEntity<Object> handleConflict(RestException ex, WebRequest request) {
		log.error("Handling exception {}", ex.getMessage());
		return ResponseEntity.status(ex.getStatus()).body(ex);
	}

	@ExceptionHandler(value = { NotificationHubsException.class })
	protected ResponseEntity<Object> handleConflict(NotificationHubsException ex, WebRequest request) {
		log.error("Handling exception {}", ex.getMessage());
		return ResponseEntity.status(400).body(ex);
	}

}
