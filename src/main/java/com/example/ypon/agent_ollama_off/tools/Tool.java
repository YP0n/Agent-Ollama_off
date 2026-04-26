package com.example.ypon.agent_ollama_off.tools;

import java.util.Map;

public interface Tool {
	String name();
	String execute(Map<String, Object> args);
}
