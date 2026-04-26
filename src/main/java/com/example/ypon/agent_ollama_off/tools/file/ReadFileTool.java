package com.example.ypon.agent_ollama_off.tools.file;

import com.example.ypon.agent_ollama_off.tools.Tool;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

@Component
public class ReadFileTool implements Tool {
	
	public String readFile(String path) {
		
		File file = new File(path);
		
		if (!file.exists()) {
			return "File not found";
		}
		if (!file.isFile()) {
			return "Path is not a file";
		}
		if (!file.canRead()) {
			return "File is not readable";
		}
		
		try {
			return Files.readString(file.toPath(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			return "Error reading file: " + e.getMessage();}
	}
	
	@Override
	public String name() {
		
		return "read_file";
	}
	
	@Override
	public String execute(Map<String, Object> args) {
		
		Object pathValue = args.get("path");
		
		if (pathValue == null) {
			return "Missing required argument: path";
		}
		
		String path = String.valueOf(pathValue).trim();
		
		if (path.isEmpty()) {
			return "Path must not be empty";
		}
		return readFile(path);
	}
}
