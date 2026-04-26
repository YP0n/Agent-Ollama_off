package com.example.ypon.agent_ollama_off.controllers;

import com.example.ypon.agent_ollama_off.agents.AgentService;
import com.example.ypon.agent_ollama_off.dto.responses.AgentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/agent")
public class AgentController {
	
	private final AgentService agent;
	
	@PostMapping
	public AgentResponse ask(@RequestBody String input) {
		
		return agent.handle(input);
	}
}

