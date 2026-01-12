package ke.co.whatsappai.agentic.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.*;

/**
 * Generic AI Message Interpreter
 * Supports OpenAI GPT or any LLM API
 * Dynamically extracts intent and entities
 */
@Service
public class AiMessageInterpreter {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${openai.api.key}")
    private String openAiKey;

    @Value("${openai.api.url:https://api.openai.com/v1/chat/completions}")
    private String openAiUrl;

    private static final String MODEL = "gpt-4"; // or gpt-3.5-turbo

    /**
     * Interprets any customer message.
     * Returns a map with:
     * - "intent" : string
     * - "entities" : Map<String, Object>
     * - "raw_message" : String
     */
    public Map<String, Object> interpretMessage(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("raw_message", message);

        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("model", MODEL);
            payload.put("messages", List.of(
                    Map.of("role", "system", "content", "You are a multi-tenant customer support assistant. Extract intent and entities from the user's message."),
                    Map.of("role", "user", "content", message)
            ));
            payload.put("temperature", 0);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(openAiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(openAiUrl, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = mapper.readTree(response.getBody());
                JsonNode msgNode = root.path("choices").get(0).path("message").path("content");
                String aiText = msgNode.asText();

                // Expecting AI to return JSON string: { "intent":"x", "entities": { ... } }
                try {
                    JsonNode aiJson = mapper.readTree(aiText);
                    result.put("intent", aiJson.path("intent").asText("generic_lookup"));
                    if (aiJson.has("entities")) {
                        Map<String, Object> entities = mapper.convertValue(aiJson.path("entities"), Map.class);
                        result.put("entities", entities);
                    } else {
                        result.put("entities", Map.of());
                    }
                } catch (Exception parseEx) {
                    // Fallback if AI didn't return JSON
                    result.put("intent", "generic_lookup");
                    result.put("entities", Map.of());
                }
            } else {
                // AI API call failed
                result.put("intent", "generic_lookup");
                result.put("entities", Map.of());
            }

        } catch (Exception e) {
            result.put("intent", "generic_lookup");
            result.put("entities", Map.of());
        }

        return result;
    }

    /**
     * Formats a reply to send to WhatsApp.
     * Replaces placeholders like {{entity_name}} with tenant API response values
     */
    public String formatReply(JsonNode tenantResponse, String replyTemplate) {
        if (tenantResponse == null || tenantResponse.size() == 0) {
            return replyTemplate != null ? replyTemplate : "Thank you — we received your message.";
        }

        String reply = replyTemplate != null ? replyTemplate : "";
        Iterator<Map.Entry<String, JsonNode>> fields = tenantResponse.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            reply = reply.replace("{{" + entry.getKey() + "}}", entry.getValue().asText(""));
        }

        return reply;
    }


    /**
     * Example: Build dynamic tenant payload using AI entities
     */
    public Map<String, Object> buildTenantPayload(String rawMessage, Map<String, Object> entities) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("query", rawMessage);
        payload.put("timestamp", System.currentTimeMillis());
        if (entities != null) payload.putAll(entities);
        return payload;
    }
}
