package com.example.ypon.agent_ollama_off.agents;

import com.example.ypon.agent_ollama_off.dto.requests.ToolRequest;
import com.example.ypon.agent_ollama_off.exceptions.ParseException;
import com.example.ypon.agent_ollama_off.llms.OllamaClient;
import com.example.ypon.agent_ollama_off.tools.ToolParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

@ExtendWith(MockitoExtension.class)
class StructuredReplyServiceTest {
	
	@Mock private OllamaClient ollama;
	@Mock private ToolParser parser;
	@Mock private AgentPromptFactory factory;
	
	@InjectMocks private StructuredReplyService service;
	
	@Test
	@DisplayName("Має повернути результат з другої спроби, якщо перша була невдала")
	void requestStructuredReply() {
		
		//Given
		String basePrompt = "Покажи файли";
		String badResponse = "Я не знаю як повернути JSON...";
		String repairedPrompt = "Виправ свою відповідь";
		String goodResponse = "{\"tool\":\"list_files\"}";
		ToolRequest expectedRequest = new ToolRequest("list_files", Map.of(), "");
		
		//When
		// Спроба 1: Ollama дає погану відповідь
		when(ollama.chat(basePrompt)).thenReturn(badResponse);
		// Парсер каже: "Це не валідний об'єкт" (Optional.empty)
		when(parser.parse(badResponse)).thenReturn(java.util.Optional.empty());
		// Фабрика створює промт для виправлення
		when(factory.buildRepairPrompt(basePrompt, badResponse)).thenReturn(repairedPrompt);
		
		// Спроба 2: Ollama отримує repairPrompt і дає гарну відповідь
		when(ollama.chat(repairedPrompt)).thenReturn(goodResponse);
		// Тепер парcер успішно створює об'єкт
		when(parser.parse(goodResponse)).thenReturn(java.util.Optional.of(expectedRequest));
		
		//When
		ToolRequest result = service.requestStructuredReply(basePrompt);
		
		//Then
		assertNotNull(result);
		assertEquals("list_files", result.tool());
		
		// Verify
		verify(factory).buildRepairPrompt(basePrompt, badResponse);
		verify(ollama, times(2)).chat(anyString());
	}
	
	@Test
	@DisplayName("Має викинути ParseException після двох невдалих спроб")
	void shouldThrowExceptionAfterMaxAttempts() {
		
		// Given
		String prompt = "test prompt";
		String badResponse = "Невалідна відповідь";
		
		//When
		when(ollama.chat(anyString())).thenReturn(badResponse);
		when(parser.parse(anyString())).thenReturn(Optional.empty());
		when(factory.buildRepairPrompt(anyString(), anyString())).thenReturn("repaired prompt");
		
		//Then
		assertThrows(ParseException.class, () -> {
				service.requestStructuredReply(prompt);
		});
		
		// Verify
		verify(ollama, times(2)).chat(anyString());
	}
	
}