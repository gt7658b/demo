package com.example.demo.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.demo.exception.ListingDataUnavailableException;
import com.example.demo.exception.ListingValidationException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(ListingValidationException.class)
	public ResponseEntity<Map<String, String>> handleValidationError(ListingValidationException exception) {
		return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
	}

	@ExceptionHandler(ListingDataUnavailableException.class)
	public ResponseEntity<Map<String, String>> handleUnavailableData(ListingDataUnavailableException exception) {
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
				.body(Map.of("message", "System not available now"));
	}
}
