package com.example.ypon.agent_ollama_off.tools;

import com.example.ypon.agent_ollama_off.dto.requests.ToolRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ToolDispatcher {
	
	private final Map<String, Tool> toolsByName;
	
	public ToolDispatcher(List<Tool> tools) {
		this.toolsByName = tools.stream()
				.collect(Collectors.toMap(Tool::name, Function.identity()));
	}
	
	public String dispatch(ToolRequest request) {
		
		Tool tool = toolsByName.get(request.tool());
		
		if (tool == null) {
			return "Unknown tool: " + request.tool();
		}
		
		return tool.execute(request.arguments());
	}
	
}
