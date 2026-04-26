package com.example.ypon.agent_ollama_off.tools.file;

import com.example.ypon.agent_ollama_off.tools.Tool;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class ListFilesTool implements Tool {
	
	public List<String> listFiles(String path) {
		
		File dir = new File(path);
		
		if (!dir.exists() || !dir.isDirectory()) {
			
			return List.of("Path not found");
		}
		
		return Arrays.stream(Objects.requireNonNull(dir.listFiles()))
				.map(File::getName)
				.toList();
	}
	
	@Override
	public String name() {
		return "list_files";
	}
	
	@Override
	public String execute(Map<String, Object> args) {
		
		Object pathValue = args.get("path");
		
		if (pathValue == null) {
			pathValue = args.get("directory");
		}
		if (pathValue == null) {
			return "Missing required argument: path";
		}
		String path = String.valueOf(pathValue).trim();
		
		List<String> files = listFiles(path);
		return String.join(", ", files);
	}
}
