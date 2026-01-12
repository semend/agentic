package ke.co.whatsappai.agentic.controller;

import ke.co.whatsappai.agentic.config.JwtUtil;
import ke.co.whatsappai.agentic.entity.AiService;
import ke.co.whatsappai.agentic.repository.AiServiceRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/services")
public class AiServiceController {

    private final AiServiceRepository serviceRepo;
    private final JwtUtil jwtUtil;

    public AiServiceController(AiServiceRepository serviceRepo, JwtUtil jwtUtil) {
        this.serviceRepo = serviceRepo;
        this.jwtUtil = jwtUtil;
    }

    private UUID getTenantId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return UUID.fromString(jwtUtil.extractUserId(token));
    }

    private String getEnvironment(String env) {
        return env == null ? "SANDBOX" : env.toUpperCase();
    }

    // -----------------------------
    // LIST SERVICES
    // -----------------------------
    @GetMapping
    public Map<String, Object> list(
            @RequestHeader("Authorization") String auth,
            @RequestParam(defaultValue = "SANDBOX") String env) {

        UUID tenantId = getTenantId(auth);

        List<AiService> services =
                serviceRepo.findByTenantIdAndEnvironment(tenantId, getEnvironment(env));

        return Map.of("services", services);
    }

    // -----------------------------
    // CREATE SERVICE
    // -----------------------------
    @PostMapping
    public AiService create(
            @RequestHeader("Authorization") String auth,
            @RequestParam(defaultValue = "SANDBOX") String env,
            @RequestBody AiService service) {

        UUID tenantId = getTenantId(auth);

        service.setTenantId(tenantId);
        service.setEnvironment(getEnvironment(env));
        service.setActive(true);

        return serviceRepo.save(service);
    }

    // -----------------------------
    // UPDATE SERVICE
    // -----------------------------
    @PutMapping("/{id}")
    public AiService update(
            @RequestHeader("Authorization") String auth,
            @PathVariable UUID id,
            @RequestBody AiService updated) {

        UUID tenantId = getTenantId(auth);

        AiService existing = serviceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found"));

        if (!existing.getTenantId().equals(tenantId)) {
            throw new RuntimeException("Unauthorized");
        }

        // Allowed updates only
        existing.setName(updated.getName());
        existing.setEndpoint(updated.getEndpoint());
        existing.setMethod(updated.getMethod());
        existing.setAuthType(updated.getAuthType());
        existing.setAuthToken(updated.getAuthToken());
        existing.setHeaders(updated.getHeaders());
        existing.setBody(updated.getBody());
        existing.setRequestFields(updated.getRequestFields());
        existing.setResponseMapping(updated.getResponseMapping());
        existing.setReplyTemplate(updated.getReplyTemplate());
        existing.setChannels(updated.getChannels());
        existing.setAiMode(updated.getAiMode());
        existing.setSla(updated.getSla());
        existing.setPriority(updated.getPriority());

        return serviceRepo.save(existing);
    }

    // -----------------------------
    // DELETE SERVICE
    // -----------------------------
    @DeleteMapping("/{id}")
    public Map<String, String> delete(
            @RequestHeader("Authorization") String auth,
            @PathVariable UUID id) {

        UUID tenantId = getTenantId(auth);

        AiService service = serviceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found"));

        if (!service.getTenantId().equals(tenantId)) {
            throw new RuntimeException("Unauthorized");
        }

        serviceRepo.delete(service);
        return Map.of("message", "Deleted successfully");
    }

    // -----------------------------
    // ACTIVATE / DEACTIVATE
    // -----------------------------
    @PutMapping("/{id}/active")
    public AiService toggleActive(
            @RequestHeader("Authorization") String auth,
            @PathVariable UUID id,
            @RequestBody Map<String, Boolean> body) {

        UUID tenantId = getTenantId(auth);

        AiService service = serviceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found"));

        if (!service.getTenantId().equals(tenantId)) {
            throw new RuntimeException("Unauthorized");
        }

        service.setActive(body.getOrDefault("active", service.isActive()));
        return serviceRepo.save(service);
    }

    // -----------------------------
    // ROTATE SERVICE API KEY
    // -----------------------------
    @PostMapping("/{id}/rotate-key")
    public AiService rotateKey(
            @RequestHeader("Authorization") String auth,
            @PathVariable UUID id) {

        UUID tenantId = getTenantId(auth);

        AiService service = serviceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found"));

        if (!service.getTenantId().equals(tenantId)) {
            throw new RuntimeException("Unauthorized");
        }

        service.setApiKey(
                "sk_" + UUID.randomUUID().toString().replace("-", "").substring(0, 32)
        );

        return serviceRepo.save(service);
    }
}
