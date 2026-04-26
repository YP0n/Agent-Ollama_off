package com.example.ypon.agent_ollama_off.agents;

import com.example.ypon.agent_ollama_off.dto.requests.ToolRequest;
import com.example.ypon.agent_ollama_off.tools.ToolParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ToolParserTest {
	
	private final ToolParser parser = new ToolParser(new ObjectMapper());
	
	@Test
	@DisplayName("Парсер має повертати порожній Optional, якщо JSON не валідний")
	void shouldReturnEmptyOptionalForInvalidJson() {
		
		//Given
		String rawInput = "Це не JSON";
		
		//When
		Optional<ToolRequest> result = parser.parse(rawInput);
		
		//Then
		assertTrue(result.isEmpty());
	}
	
	@Test
	@DisplayName("Парсер має повертати ToolRequest з порожніми аргументами, якщо вони відсутні в JSON")
	void shouldHandleMissingArguments() {
		
		//Given
		String json = "{\"tool\": \"list_files\"}"; // arguments відсутні
		
		//When
		Optional<ToolRequest> result = parser.parse(json);
		
		//Then
		assertTrue(result.isPresent());
		assertTrue(result.get().arguments().isEmpty());
	}
	
}
