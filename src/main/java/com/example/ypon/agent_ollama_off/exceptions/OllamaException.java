package com.example.ypon.agent_ollama_off.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
public class OllamaException extends RuntimeException {
	
	public OllamaException(String message) {
		super(message);
	}
}
