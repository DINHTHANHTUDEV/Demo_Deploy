
package com.example.demo.service;

import java.util.List;
import java.util.Map;


public interface ChatService {
    String getAIResponse(String userMessage, List<Map<String, Object>> history);
}