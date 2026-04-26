package com.example.ypon.agent_ollama_off.agents;

import com.example.ypon.agent_ollama_off.dto.requests.ToolRequest;
import com.example.ypon.agent_ollama_off.dto.responses.AgentResponse;
import com.example.ypon.agent_ollama_off.tools.ToolDispatcher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgentServiceTest {
	
	@Mock private ReadFileResponsePolicy responsePolicy;
	@Mock private StructuredReplyService replyService;
	@Mock private ToolDispatcher dispatcher;
	@Mock private AgentPromptFactory factory;
	
	@InjectMocks private AgentService agentService;
	
	@Test
	@DisplayName("Має повертати пряму відповідь, якщо інструменти не потрібні")
	void shouldReturnDirectResponse() {
		
		// Given
		String input = "Привіт";
		String initialPrompt = "Ти агент...";
		String aiMessage = "Привіт, чим допомогти?";
		ToolRequest mockReply = new ToolRequest("none", Map.of(), aiMessage);
		
		// When
		when(factory.buildInitialPrompt(input)).thenReturn(initialPrompt);
		when(replyService.requestStructuredReply(initialPrompt)).thenReturn(mockReply);
		
		AgentResponse response = agentService.handle(input);
		
		// Then
		assertEquals(AgentStatus.OK, response.status());
		assertEquals(aiMessage, response.message());
		verifyNoInteractions(responsePolicy, dispatcher);
	}
	
	@Test
	@DisplayName("Агент має викликати list_files, коли отримано відповідний запит")
	void shouldExecuteListFilesTool() {
		
		// Given
		String input = "Які файли є в папці?";
		String aiMessage = "Ось ваші файли";
		ToolRequest toolReq = new ToolRequest("list_files", Map.of("path", "./"), "");
		ToolRequest finalReq = new ToolRequest("none", Map.of(), aiMessage);
		
		// When
		when(factory.buildInitialPrompt(anyString())).thenReturn("initial_prompt");
		when(factory.buildToolFollowUpPrompt(anyString(), any(), anyString())).thenReturn("followup prompt");
		when(replyService.requestStructuredReply(anyString()))
				.thenReturn(toolReq) //1 iteration Для "initial_prompt"
				.thenReturn(finalReq);//2 iteration Для "follow_up_prompt"
		when(responsePolicy.shouldReturnDirectly(anyString(), any(), anyString())).thenReturn(false);
		when(dispatcher.dispatch(toolReq)).thenReturn("file1.txt");
		
		AgentResponse response = agentService.handle(input);
		
		// Then
		verify(dispatcher).dispatch(toolReq);
		assertEquals(aiMessage, response.message());
		verify(replyService, times(2)).requestStructuredReply(anyString());
	}
	
	@Test
	@DisplayName("Має повертати AgentStatus.ERROR, якщо MAX_STEPS перевищено")
	void shouldReturnErrorAfterMaxSteps() {
		
		// Given
		String input = "Складне завдання";
		ToolRequest toolReq = new ToolRequest("some_tool", Map.of(), "");
		
		// When
		when(factory.buildInitialPrompt(anyString())).thenReturn("initial_prompt");
		when(factory.buildToolFollowUpPrompt(anyString(), any(), anyString())).thenReturn("followup prompt");
		when(replyService.requestStructuredReply(anyString())).thenReturn(toolReq);
		when(responsePolicy.shouldReturnDirectly(anyString(), any(), anyString())).thenReturn(false);
		when(dispatcher.dispatch(toolReq)).thenReturn("tool result");
		
		AgentResponse response = agentService.handle(input);
		
		// Then
		assertEquals(AgentStatus.ERROR, response.status());
		assertEquals("Agent exceeded the maximum number of tool steps", response.message());
		
		verify(replyService, times(5)).requestStructuredReply(anyString());
		verify(dispatcher, times(5)).dispatch(any());
	}
	
}