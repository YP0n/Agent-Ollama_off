package com.example.ypon.agent_ollama_off.configs;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

	@Bean
	ObjectMapper objectMapper() {
		
		return new ObjectMapper();
	}
	
	@Bean
	RestTemplate restTemplate() {
		
		return new RestTemplate();
	}
}
