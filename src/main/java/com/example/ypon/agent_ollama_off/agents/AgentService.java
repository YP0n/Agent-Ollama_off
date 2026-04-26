package com.example.ypon.agent_ollama_off.agents;

import com.example.ypon.agent_ollama_off.dto.requests.ToolRequest;
import com.example.ypon.agent_ollama_off.dto.responses.AgentResponse;
import com.example.ypon.agent_ollama_off.exceptions.ParseException;
import com.example.ypon.agent_ollama_off.tools.ToolDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.example.ypon.agent_ollama_off.agents.AgentStatus.ERROR;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentService {
	
	private final ReadFileResponsePolicy responsePolicy;
	private final StructuredReplyService replyService;
	
	private static final int MAX_STEPS = 5;
	private static final String EXCEEDED_STEPS_MESSAGE = "Agent exceeded the maximum number of tool steps";
	private static final String NULL_RESPONSE_MESSAGE = "Received null response from Ollama";
	
	private final ToolDispatcher dispatcher;
	private final AgentPromptFactory factory;
	
	public AgentResponse handle(String userInput) {
		String prompt = factory.buildInitialPrompt(userInput);
		String lastToolResult = null;
		
		try {
			for (int step = 0; step < MAX_STEPS; step++) {
				
				ToolRequest request = replyService.requestStructuredReply(prompt);
				
				if (request == null) {
					return new AgentResponse(ERROR, NULL_RESPONSE_MESSAGE);
				}
				
				if ("none".equals(request.tool())) {
					if (request.response() == null || request.response().isBlank()) {
						prompt = factory.buildRepairPrompt(
								factory.buildToolFollowUpPrompt(userInput, request, lastToolResult),
								"{\"tool\":\"none\",\"arguments\":{},\"response\":\"\"}"
						);
						continue;
					}
					
					return new AgentResponse(AgentStatus.OK, request.response());
				}
				
				String toolResult = dispatcher.dispatch(request);
				lastToolResult = toolResult;
				
				if (responsePolicy.shouldReturnDirectly(userInput, request, toolResult)) {
					return new AgentResponse(AgentStatus.OK, toolResult);
				}
				
				prompt = factory.buildToolFollowUpPrompt(userInput, request, toolResult);
			}
			return new AgentResponse(ERROR, EXCEEDED_STEPS_MESSAGE);
		} catch (ParseException ex) {
			return new AgentResponse(ERROR, ex.getMessage());
		}
	}
	
}
