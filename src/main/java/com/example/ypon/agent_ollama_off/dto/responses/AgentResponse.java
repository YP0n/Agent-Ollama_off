package com.example.ypon.agent_ollama_off.dto.responses;

import com.example.ypon.agent_ollama_off.agents.AgentStatus;

public record AgentResponse(AgentStatus status, String message) {}
