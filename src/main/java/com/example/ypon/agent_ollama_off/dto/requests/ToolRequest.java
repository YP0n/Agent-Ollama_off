package com.example.ypon.agent_ollama_off.dto.requests;

import java.util.Map;

public record ToolRequest (
	
	String tool,
	Map<String, Object> arguments,
	String response
){}
