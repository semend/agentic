package ke.co.whatsappai.agentic.service;

import ke.co.whatsappai.agentic.config.JwtUtil;
import ke.co.whatsappai.agentic.entity.Tenant;
import ke.co.whatsappai.agentic.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private TenantRepository tenantRepo;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // ------------------------------------------------------------------------
    // AFTER OTP — USER SETS PASSWORD (OPTIONAL BUT RECOMMENDED FOR ENTERPRISE)
    // ------------------------------------------------------------------------
    public void setPassword(String tenantId, String newPassword) {
        if (newPassword == null || newPassword.length() < 8) {
            throw new RuntimeException("Password must be at least 8 characters");
        }

        // Convert tenantId String -> UUID
        UUID tenantUuid = parseTenantId(tenantId);

        Tenant tenant = tenantRepo.findById(tenantUuid)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        tenant.setPasswordHash(encoder.encode(newPassword));
        tenant.setEmailVerified(true);  // Final confirmation
        tenantRepo.save(tenant);
    }

    // ------------------------------------------------------------------------
    // ENTERPRISE LOGIN — EMAIL OR USERNAME + PASSWORD
    // ------------------------------------------------------------------------
    public String loginWithPassword(String identifier, String password) {
        if (identifier == null || password == null) {
            throw new RuntimeException("Email/username and password required");
        }

        Tenant tenant = tenantRepo.findByEmail(identifier)
                .or(() -> tenantRepo.findByUsername(identifier))
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!tenant.isEmailVerified()) {
            throw new RuntimeException("Please complete OTP verification first");
        }

        if (tenant.getPasswordHash() == null ||
                !encoder.matches(password, tenant.getPasswordHash())) {
            throw new RuntimeException("Invalid password");
        }

        return jwtUtil.generateToken(tenant.getId().toString(), tenant.getEmail(), tenant.getRole());
    }

    // ------------------------------------------------------------------------
    // OPTIONAL: Allow username change later
    // ------------------------------------------------------------------------
    public void setUsername(String tenantId, String username) {
        UUID tenantUuid = parseTenantId(tenantId);

        Tenant tenant = tenantRepo.findById(tenantUuid)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        if (tenantRepo.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already taken");
        }

        tenant.setUsername(username);
        tenantRepo.save(tenant);
    }

    // ------------------------------------------------------------------------
    // HELPER: Parse String tenantId -> UUID with error handling
    // ------------------------------------------------------------------------
    private UUID parseTenantId(String tenantId) {
        try {
            return UUID.fromString(tenantId);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid tenant ID format");
        }
    }
}
