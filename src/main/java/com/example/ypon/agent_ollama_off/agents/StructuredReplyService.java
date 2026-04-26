package com.example.ypon.agent_ollama_off.agents;

import com.example.ypon.agent_ollama_off.dto.requests.ToolRequest;
import com.example.ypon.agent_ollama_off.exceptions.ParseException;
import com.example.ypon.agent_ollama_off.llms.OllamaClient;
import com.example.ypon.agent_ollama_off.tools.ToolParser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StructuredReplyService {
	
	private static final int MAX_PARSE_ATTEMPTS = 2;
	
	private final OllamaClient ollama;
	private final ToolParser parser;
	private final AgentPromptFactory factory;
	
	public ToolRequest requestStructuredReply(String basePrompt) {
		String prompt = basePrompt;
		
		for (int attempt = 0; attempt < MAX_PARSE_ATTEMPTS; attempt++) {
			String rawResponse = ollama.chat(prompt);
			
			var parsed = parser.parse(rawResponse);
			if (parsed.isPresent()) {
				return parsed.get();
			}
			
			prompt = factory.buildRepairPrompt(basePrompt, rawResponse);
		}
		
		throw new ParseException("Failed to parse Ollama response after " + MAX_PARSE_ATTEMPTS + " attempts");
	}
}
