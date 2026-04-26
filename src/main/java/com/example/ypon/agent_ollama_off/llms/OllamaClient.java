package com.example.ypon.agent_ollama_off.llms;

import com.example.ypon.agent_ollama_off.exceptions.OllamaException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class OllamaClient {
	
	private static final String RESPONSE_KEY = "Invalid response from Ollama";
	@Value("${ollama.url}")
	private String url;
	@Value("${ollama.model}")
	private String model;
	
	private final RestTemplate rest;
	
	public String chat(String prompt) {
		
		Map<String, Object> body = Map.of(
				"model", model,
				"prompt", prompt,
				"stream", false
		);
		
		var response = rest.postForObject(
				url,
				body,
				Map.class
		);
		if (response == null || !response.containsKey("response")) {
			throw new OllamaException(RESPONSE_KEY);
		}
		return (String) response.get("response");
	}
	
}
