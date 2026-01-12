package ke.co.whatsappai.agentic.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ke.co.whatsappai.agentic.entity.AiService;
import ke.co.whatsappai.agentic.entity.TenantSubscription;
import ke.co.whatsappai.agentic.repository.AiServiceRepository;
import ke.co.whatsappai.agentic.repository.TenantSubscriptionRepository;
import ke.co.whatsappai.agentic.service.AiMessageInterpreter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;

/**
 * Multi-tenant WhatsApp webhook with AI-powered routing
 */
@RestController
@RequestMapping("/webhook/whatsapp")
public class WhatsAppWebhookController {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppWebhookController.class);

    private final TenantSubscriptionRepository subscriptionRepo;
    private final AiServiceRepository aiServiceRepo;
    private final RestTemplate restTemplate;
    private final ObjectMapper mapper;
    private final AiMessageInterpreter aiInterpreter;

    @Value("${whatsapp.token:}")
    private String platformWhatsappToken;

    @Value("${whatsapp.phone-id:}")
    private String platformPhoneId;

    public WhatsAppWebhookController(
            TenantSubscriptionRepository subscriptionRepo,
            AiServiceRepository aiServiceRepo,
            RestTemplate restTemplate,
            ObjectMapper mapper,
            AiMessageInterpreter aiInterpreter
    ) {
        this.subscriptionRepo = subscriptionRepo;
        this.aiServiceRepo = aiServiceRepo;
        this.restTemplate = restTemplate;
        this.mapper = mapper;
        this.aiInterpreter = aiInterpreter;
    }

    // ---------------------------------------------------------------------
    // Webhook verification (Meta)
    // ---------------------------------------------------------------------
    @GetMapping
    public ResponseEntity<String> verify(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.challenge") String challenge,
            @RequestParam("hub.verify_token") String token
    ) {
        if ("subscribe".equals(mode) && "kenya2025verify".equals(token)) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Forbidden");
    }

    // ---------------------------------------------------------------------
    // Incoming WhatsApp messages
    // ---------------------------------------------------------------------
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> receive(@RequestBody JsonNode payload) {

        try {
            JsonNode value = payload
                    .path("entry").path(0)
                    .path("changes").path(0)
                    .path("value");

            if (value.isMissingNode()) {
                log.warn("Invalid webhook payload structure");
                return ResponseEntity.ok("Ignored");
            }

            // Resolve subscription
            String phoneNumberId = value.path("metadata").path("phone_number_id").asText(null);
            String displayPhone = value.path("metadata").path("display_phone_number").asText(null);

            TenantSubscription sub = resolveSubscription(phoneNumberId, displayPhone);
            if (sub == null || !sub.isActive()) {
                log.warn("Inactive or unknown subscription phoneId={} phone={}", phoneNumberId, displayPhone);
                return ResponseEntity.ok("Ignored");
            }

            JsonNode messageNode = value.path("messages").path(0);
            if (messageNode.isMissingNode()) return ResponseEntity.ok("No message");

            String from = messageNode.path("from").asText();
            String messageText = extractText(messageNode);

            log.info("Incoming WA message tenant={} sub={} from={}",
                    sub.getTenantId(), sub.getId(), from);

            // 1️⃣ AI interpretation
            Map<String, Object> aiResult = aiInterpreter.interpretMessage(messageText);
            Map<String, Object> entities = (Map<String, Object>)
                    aiResult.getOrDefault("entities", Map.of());

            // to do - get env dynamically
            String env = "PROD"; // or determine dynamically from subscription

            // 2️⃣ Resolve active AI service
            AiService service = aiServiceRepo
                    .findFirstByTenantIdAndEnvironmentAndActiveTrueOrderByCreatedAtDesc(sub.getTenantId(),
                            env)
                    .orElse(null);

            if (service == null) {
                sendReply(sub, from,
                        "Hello 👋 This business has not yet configured automated support.");
                return ResponseEntity.ok("No service");
            }

            // 3️⃣ Build tenant request payload
            Map<String, Object> tenantPayload =
                    aiInterpreter.buildTenantPayload(messageText, entities);

            tenantPayload.putAll(buildBasePayload(messageText, from, sub));

            if (service.hasCustomBody()) {
                tenantPayload.putAll(renderCustomBody(service, messageText, from, sub));
            }

            // 4️⃣ Headers
            HttpHeaders headers = buildHeaders(service);
            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(tenantPayload, headers);

            // 5️⃣ Call tenant endpoint
            ResponseEntity<JsonNode> tenantResponse;
            try {
                tenantResponse = restTemplate.exchange(
                        service.getEndpoint(),
                        HttpMethod.valueOf(service.getMethod()),
                        entity,
                        JsonNode.class
                );
            } catch (RestClientException ex) {
                log.error("Tenant endpoint failed: {}", ex.getMessage());
                sendReply(sub, from,
                        Optional.ofNullable(service.getReplyTemplate())
                                .orElse("Sorry, we couldn’t process your request right now."));
                return ResponseEntity.ok("Tenant failure");
            }

            // 6️⃣ Format & reply
            String reply = aiInterpreter.formatReply(
                    tenantResponse.getBody(),
                    service.getReplyTemplate()
            );

            sendReply(sub, from, reply);
            return ResponseEntity.ok("Processed");

        } catch (Exception e) {
            log.error("Webhook error", e);
            return ResponseEntity.ok("Error");
        }
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    private TenantSubscription resolveSubscription(String phoneId, String phone) {
        if (StringUtils.hasText(phoneId)) {
            return subscriptionRepo.findByPhoneNumberId(phoneId).orElse(null);
        }
        if (StringUtils.hasText(phone)) {
            return subscriptionRepo.findByPhone(phone).orElse(null);
        }
        return null;
    }

    private String extractText(JsonNode message) {
        if (message.has("text")) {
            return message.path("text").path("body").asText("");
        }
        if (message.has("interactive")) {
            JsonNode interactive = message.path("interactive");
            if (interactive.has("button_reply")) {
                return interactive.path("button_reply").path("title").asText("");
            }
            if (interactive.has("list_reply")) {
                return interactive.path("list_reply").path("title").asText("");
            }
        }
        return "";
    }

    private Map<String, Object> buildBasePayload(String msg, String from, TenantSubscription sub) {
        Map<String, Object> base = new HashMap<>();
        base.put("query", msg);
        base.put("from", from);
        base.put("channel", "whatsapp");
        base.put("tenantId", sub.getTenantId());
        base.put("subscriptionId", sub.getId());
        base.put("timestamp", Instant.now().toEpochMilli());
        return base;
    }

    private Map<String, Object> renderCustomBody(
            AiService service, String msg, String from, TenantSubscription sub
    ) {
        try {
            String rendered = service.getBody()
                    .replace("{{message}}", msg)
                    .replace("{{from}}", from)
                    .replace("{{tenantId}}", sub.getTenantId().toString())
                    .replace("{{subscriptionId}}", sub.getId().toString());

            return mapper.convertValue(mapper.readTree(rendered), Map.class);
        } catch (Exception e) {
            log.warn("Custom body render failed: {}", e.getMessage());
            return Map.of();
        }
    }

    private HttpHeaders buildHeaders(AiService service) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        if (StringUtils.hasText(service.getHeaders())) {
            try {
                JsonNode node = mapper.readTree(service.getHeaders());
                node.fields().forEachRemaining(h ->
                        headers.add(h.getKey(), h.getValue().asText()));
            } catch (Exception ignored) {}
        }

        if ("bearer".equalsIgnoreCase(service.getAuthType())) {
            headers.setBearerAuth(service.getAuthToken());
        } else if ("basic".equalsIgnoreCase(service.getAuthType())) {
            headers.add(HttpHeaders.AUTHORIZATION, "Basic " + service.getAuthToken());
        }

        return headers;
    }

    private void sendReply(TenantSubscription sub, String to, String text) {
        String token = StringUtils.hasText(sub.getWhatsappToken())
                ? sub.getWhatsappToken()
                : platformWhatsappToken;

        String phoneId = StringUtils.hasText(sub.getPhoneNumberId())
                ? sub.getPhoneNumberId()
                : platformPhoneId;

        if (!StringUtils.hasText(token) || !StringUtils.hasText(phoneId)) {
            log.error("Missing WhatsApp config for sub {}", sub.getId());
            return;
        }

        String url = "https://graph.facebook.com/v20.0/" + phoneId + "/messages";

        Map<String, Object> body = Map.of(
                "messaging_product", "whatsapp",
                "to", to,
                "type", "text",
                "text", Map.of("body", text)
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        restTemplate.postForEntity(url, new HttpEntity<>(body, headers), String.class);
    }


    // ---------------------------------------------------------------------
    // MOCK WhatsApp endpoint (Option 1 testing only)
    // ---------------------------------------------------------------------
    @PostMapping(value = "/mock", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> receiveMock(@RequestBody Map<String, String> payload) {

        try {
            String from = payload.get("from");   // +2547...
            String messageText = payload.get("text");
            String phone = payload.get("phone"); // business phone (subscription)

            if (!StringUtils.hasText(from) || !StringUtils.hasText(messageText)) {
                return ResponseEntity.badRequest().body("Missing from or text");
            }

            // Resolve subscription by phone (same logic, simpler input)
            TenantSubscription sub = subscriptionRepo.findByPhone(phone).orElse(null);

            if (sub == null || !sub.isActive()) {
                log.warn("Mock message rejected. Unknown or inactive phone={}", phone);
                return ResponseEntity.ok("Ignored");
            }

            log.info("📩 MOCK WhatsApp message tenant={} sub={} from={}",
                    sub.getTenantId(), sub.getId(), from);

            // 1️⃣ AI interpretation
            Map<String, Object> aiResult = aiInterpreter.interpretMessage(messageText);
            Map<String, Object> entities = (Map<String, Object>)
                    aiResult.getOrDefault("entities", Map.of());

            String env = "PROD";

            // 2️⃣ Resolve AI service
            AiService service = aiServiceRepo
                    .findFirstByTenantIdAndEnvironmentAndActiveTrueOrderByCreatedAtDesc(
                            sub.getTenantId(), env)
                    .orElse(null);

            if (service == null) {
                log.warn("No AI service configured for tenant {}", sub.getTenantId());
                return ResponseEntity.ok("No service");
            }

            // 3️⃣ Build tenant payload
            Map<String, Object> tenantPayload =
                    aiInterpreter.buildTenantPayload(messageText, entities);

            tenantPayload.putAll(buildBasePayload(messageText, from, sub));

            if (service.hasCustomBody()) {
                tenantPayload.putAll(renderCustomBody(service, messageText, from, sub));
            }

            // 4️⃣ Call tenant endpoint
            HttpHeaders headers = buildHeaders(service);
            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(tenantPayload, headers);

            ResponseEntity<JsonNode> tenantResponse =
                    restTemplate.exchange(
                            service.getEndpoint(),
                            HttpMethod.valueOf(service.getMethod()),
                            entity,
                            JsonNode.class
                    );

            // 5️⃣ Format reply (NO real WhatsApp send in mock)
            String reply = aiInterpreter.formatReply(
                    tenantResponse.getBody(),
                    service.getReplyTemplate()
            );

            log.info("🤖 MOCK reply: {}", reply);

            return ResponseEntity.ok(reply);

        } catch (Exception e) {
            log.error("Mock webhook error", e);
            return ResponseEntity.ok("Error");
        }
    }

}
