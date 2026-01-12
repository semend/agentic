package ke.co.whatsappai.agentic.controller;

import ke.co.whatsappai.agentic.config.JwtUtil;
import ke.co.whatsappai.agentic.entity.TenantProfile;
import ke.co.whatsappai.agentic.service.TenantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tenant")
public class TenantController {

    private final TenantService tenantService;
    private final JwtUtil jwtUtil;

    public TenantController(TenantService tenantService, JwtUtil jwtUtil) {
        this.tenantService = tenantService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register-profile")
    public ResponseEntity<?> registerProfile(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body
    ) {
        // Extract JWT token from header
        String token = authHeader.substring(7); // remove "Bearer "

        // Use the existing method in JwtUtil
        String email = jwtUtil.extractEmailOrUsername(token);

        // Call the service method to register profile by email
        TenantProfile profile = tenantService.registerProfileByEmail(
                email,
                body.get("phone"),
                body.get("companyName")
        );

        return ResponseEntity.ok(Map.of(
                "apiKey", profile.getApiKey(),
                "profileId", profile.getId()
        ));
    }
}
