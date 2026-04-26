package com.budgeter.studentsurvivalbudgeter.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public String getSurvivalAdvice(BigDecimal dailyAllowance, String expenseHistory) {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;

        String prompt = "You are a witty financial advisor for university students in Bangkok, specifically around UTCC. " +
                "The student has a daily allowance of " + dailyAllowance + " Baht remaining. " +
                "Here is what they recently bought: " + expenseHistory + ". " +
                "Give them a short, 1-2 sentence survival tip commenting on or criticizing their recent spending habits. " +
                "Be hyper-realistic to Bangkok/Din Daeng prices. " +
                "IMPORTANT: You MUST respond entirely in conversational Thai language. Use friendly Thai student slang (like 'มาม่า', 'พี่วิน', 'โรงอาหาร', etc.). Do not use markdown styling.";

        String safePrompt = prompt.replace("\"", "'").replace("\n", " ");
        String jsonRequest = "{\"contents\": [{\"parts\": [{\"text\": \"" + safePrompt + "\"}]}]}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(jsonRequest, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            Map<String, Object> body = response.getBody();
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) body.get("candidates");
            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");

            return (String) parts.get(0).get("text");

        } catch (Exception e) {
            e.printStackTrace();
            return "The AI is sleeping, but stick to Mama noodles from the 7-Eleven just in case!";
        }
    }

    public String chatWithAi(BigDecimal dailyAllowance, String userMessage) {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;

        String prompt = "You are a financial advisor for UTCC students in Bangkok. " +
                "The student has a daily allowance of " + dailyAllowance + " Baht remaining. " +
                "The student says: '" + userMessage + "'. " +
                "Answer directly, realistically to Din Daeng prices, and entirely in conversational Thai student slang.";

        String safePrompt = prompt.replace("\"", "'").replace("\n", " ");
        String jsonRequest = "{\"contents\": [{\"parts\": [{\"text\": \"" + safePrompt + "\"}]}]}";

        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
        org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(jsonRequest, headers);

        try {
            org.springframework.http.ResponseEntity<java.util.Map> response = restTemplate.postForEntity(url, entity, java.util.Map.class);
            java.util.Map<String, Object> body = response.getBody();
            java.util.List<java.util.Map<String, Object>> candidates = (java.util.List<java.util.Map<String, Object>>) body.get("candidates");
            java.util.Map<String, Object> content = (java.util.Map<String, Object>) candidates.get(0).get("content");
            java.util.List<java.util.Map<String, Object>> parts = (java.util.List<java.util.Map<String, Object>>) content.get("parts");
            return (String) parts.get(0).get("text");
        } catch (Exception e) {
            e.printStackTrace();
            return "AI ขอคิดแป๊บ... ระบบแอบค้างจ้า ลองถามใหม่นะ!";
        }
    }
}