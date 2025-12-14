package com.example.springboot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeepSeekService {
    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.url}")
    private String apiUrl;

    private final ObjectMapper mapper = new ObjectMapper();

    public String chat(String systemPrompt,
                       String userMessage,
                       String model,
                       Double temperature,
                       Double topP,
                       Integer maxTokens) {
        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            // 连接与读取超时（适配第三方较长响应时间）
            factory.setConnectTimeout(15000);
            factory.setReadTimeout(60000);
            RestTemplate restTemplate = new RestTemplate(factory);

            Map<String, Object> body = new HashMap<>();
            body.put("model", model == null ? "deepseek-chat" : model);
            body.put("messages", List.of(
                    Map.of("role", "system", "content", systemPrompt == null ? "You are a helpful mental health assistant." : systemPrompt),
                    Map.of("role", "user", "content", userMessage)
            ));
            if (temperature != null) body.put("temperature", temperature);
            if (topP != null) body.put("top_p", topP);
            if (maxTokens != null) body.put("max_tokens", maxTokens);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            String resp = restTemplate.postForObject(apiUrl, entity, String.class);

            JsonNode root = mapper.readTree(resp);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode msg = choices.get(0).path("message").path("content");
                if (!msg.isMissingNode()) return msg.asText();
            }
            return "对话返回格式异常或无内容，请稍后重试。";
        } catch (Exception ex) {
            return "调用 DeepSeek 接口失败：" + ex.getMessage();
        }
    }
}