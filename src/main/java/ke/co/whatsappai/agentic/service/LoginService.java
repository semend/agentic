package ke.co.whatsappai.agentic.service;

import ke.co.whatsappai.agentic.config.JwtUtil;
import ke.co.whatsappai.agentic.dto.LoginableUser;
import ke.co.whatsappai.agentic.entity.Tenant;
import ke.co.whatsappai.agentic.entity.AdminUser;
import ke.co.whatsappai.agentic.entity.UserSession;
import ke.co.whatsappai.agentic.repository.TenantRepository;
import ke.co.whatsappai.agentic.repository.AdminUserRepository;
import ke.co.whatsappai.agentic.repository.UserSessionRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class LoginService {

    private final TenantRepository tenantRepo;
    private final AdminUserRepository adminRepo;
    private final BCryptPasswordEncoder encoder;
    private final JwtUtil jwtUtil;
    private final UserSessionRepository sessionRepo;

    public LoginService(
            TenantRepository tenantRepo,
            AdminUserRepository adminRepo,
            BCryptPasswordEncoder encoder,
            JwtUtil jwtUtil,
            UserSessionRepository sessionRepo
    ) {
        this.tenantRepo = tenantRepo;
        this.adminRepo = adminRepo;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
        this.sessionRepo = sessionRepo;
    }

    /**
     * Unified login for Tenant or AdminUser.
     * Returns JWT token and user info.
     */
    public Map<String, Object> login(String email, String password) {
        LoginableUser user;

        // 1 Check tenant first
        user = tenantRepo.findByEmail(email.toLowerCase()).orElse(null);

        // 2 If not tenant, check admin
        if (user == null) {
            user = adminRepo.findByEmail(email.toLowerCase()).orElse(null);
        }

        if (user == null || !encoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }

        if (!user.isActiveOrVerified()) {
            throw new RuntimeException("User inactive or not verified");
        }

        // 3️ Generate JWT
        String token = jwtUtil.generateToken(user.getId().toString(), user.getEmail(), user.getRole());

        // 4 Save session (optional: for tenants only)
        if (user instanceof Tenant) {
            UserSession session = new UserSession();
            session.setTenantId(user.getId());
            session.setTokenId(jwtUtil.extractJti(token));
            session.setIssuedAt(LocalDateTime.now());
            session.setExpiresAt(LocalDateTime.now().plusSeconds(jwtUtil.getExpiration() / 1000));
            session.setActive(true);
            sessionRepo.save(session);
        }

        return Map.of(
                "token", token,
                "userId", user.getId(),
                "role", user.getRole()
        );
    }
}
