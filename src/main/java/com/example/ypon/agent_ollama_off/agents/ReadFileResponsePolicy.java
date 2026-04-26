package com.example.ypon.agent_ollama_off.agents;

import com.example.ypon.agent_ollama_off.dto.requests.ToolRequest;
import org.springframework.stereotype.Component;

@Component
public class ReadFileResponsePolicy {
	
	public boolean shouldReturnDirectly(String userInput, ToolRequest request, String toolResult) {
		return isReadFile(request)
			   && isDirectReadIntent(userInput)
			   && !isAnalysisIntent(userInput)
			   && !isToolError(toolResult);
	}
	
	private boolean isReadFile(ToolRequest request) {
		return "read_file".equals(request.tool());
	}
	
	private boolean isDirectReadIntent(String userInput) {
		String normalized = userInput.toLowerCase();
		
		return normalized.contains("прочитай файл")
			   || normalized.contains("покажи вміст файлу")
			   || normalized.contains("покажи файл")
			   || normalized.contains("виведи вміст файлу")
			   || normalized.contains("read file")
			   || normalized.contains("show file content");
	}
	
	private boolean isAnalysisIntent(String userInput) {
		String normalized = userInput.toLowerCase();
		
		return normalized.contains("опиши")
			   || normalized.contains("поясни")
			   || normalized.contains("проаналізуй")
			   || normalized.contains("коротко")
			   || normalized.contains("ідею")
			   || normalized.contains("summary")
			   || normalized.contains("explain");
	}
	
	private boolean isToolError(String toolResult) {
		String normalized = toolResult.toLowerCase();
		
		return normalized.startsWith("file not found")
			   || normalized.startsWith("path is not a file")
			   || normalized.startsWith("file is not readable")
			   || normalized.startsWith("error reading file")
			   || normalized.startsWith("missing required argument");
	}
}
