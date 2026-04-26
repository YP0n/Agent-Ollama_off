package com.example.ypon.agent_ollama_off.tools;

import com.example.ypon.agent_ollama_off.dto.requests.ToolRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ToolParser {
	
	private final ObjectMapper mapper;
	
	public Optional<ToolRequest> parse(String raw) {
		try {
			ToolRequest request = mapper.readValue(raw, ToolRequest.class);
			if (request.tool() == null || request.tool().isBlank()) {
				return Optional.empty();
			}
			
			Map<String, Object> arguments = request.arguments() == null ? Map.of() : request.arguments();
			String response = request.response() == null ? "" : request.response();

			return Optional.of(new ToolRequest(request.tool(), arguments, response));
		} catch (Exception e) {
			return Optional.empty();
		}
	}
}
