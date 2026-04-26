package com.example.ypon.agent_ollama_off.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class ParseException extends RuntimeException {
	
	public ParseException(String message) {
		super(message);
	}
}
