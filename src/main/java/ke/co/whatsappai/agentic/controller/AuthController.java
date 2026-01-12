package ke.co.whatsappai.agentic.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import ke.co.whatsappai.agentic.config.JwtUtil;
import ke.co.whatsappai.agentic.entity.AdminUser;
import ke.co.whatsappai.agentic.entity.Otp;
import ke.co.whatsappai.agentic.entity.Tenant;
import ke.co.whatsappai.agentic.entity.UserSession;
import ke.co.whatsappai.agentic.repository.AdminUserRepository;
import ke.co.whatsappai.agentic.repository.OtpRepository;
import ke.co.whatsappai.agentic.repository.TenantRepository;
import ke.co.whatsappai.agentic.repository.UserSessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final TenantRepository tenantRepo;
    private final AdminUserRepository adminRepo;
    private final OtpRepository otpRepo;
    private final JavaMailSender mailSender;
    private final JwtUtil jwtUtil;
    private final UserSessionRepository sessionRepo;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final Random random = new Random();

    public AuthController(
            TenantRepository tenantRepo, AdminUserRepository adminRepo,
            OtpRepository otpRepo,
            JavaMailSender mailSender,
            JwtUtil jwtUtil,
            UserSessionRepository sessionRepo
    ) {
        this.tenantRepo = tenantRepo;
        this.adminRepo = adminRepo;
        this.otpRepo = otpRepo;
        this.mailSender = mailSender;
        this.jwtUtil = jwtUtil;
        this.sessionRepo = sessionRepo;
    }

    // -------------------- SIGNUP (TENANT only) --------------------
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody Map<String, String> body) {
        String email = body.get("email").toLowerCase();
        String password = body.get("password");

        if (tenantRepo.findByEmail(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Email already registered"));
        }

        Tenant tenant = new Tenant();
        tenant.setEmail(email);
        tenant.setPasswordHash(encoder.encode(password));
        tenant.setEmailVerified(false);
        tenant.setRole("TENANT"); // Default role

        tenant = tenantRepo.save(tenant);

        sendOtp(email, tenant.getId(), "EMAIL_VERIFICATION");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Signup successful. Verify OTP.",
                        "tenantId", tenant.getId()
                ));
    }

    // -------------------- VERIFY OTP --------------------
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> body) {
        String email = body.get("email").toLowerCase();
        String code = body.get("code");

        Tenant tenant = tenantRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Otp otp = otpRepo.findByTenantIdAndCodeAndUsedFalseAndExpiresAtAfter(
                        tenant.getId(), code, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("Invalid or expired OTP"));

        otp.setUsed(true);
        otpRepo.save(otp);

        tenant.setEmailVerified(true);
        tenantRepo.save(tenant);

        String token = jwtUtil.generateToken(
                tenant.getId().toString(),
                tenant.getEmail(),
                tenant.getRole() // Include role in JWT
        );

        return ResponseEntity.ok(Map.of(
                "token", token,
                "tenantId", tenant.getId(),
                "role", tenant.getRole()
        ));
    }

    // -------------------- LOGIN --------------------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = body.get("email").toLowerCase();
        String password = body.get("password");

        Tenant tenant = tenantRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!tenant.isEmailVerified()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Email not verified"));
        }

        if (!encoder.matches(password, tenant.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
        }

        String token = jwtUtil.generateToken(
                tenant.getId().toString(),
                tenant.getEmail(),
                tenant.getRole() // Include role
        );

        // Save session //to review later
        UserSession session = new UserSession();
        session.setTenantId(tenant.getId());
        session.setTokenId(jwtUtil.extractJti(token));
        session.setIssuedAt(LocalDateTime.now());
        session.setExpiresAt(LocalDateTime.now().plusSeconds(jwtUtil.getExpiration() / 1000));
        session.setActive(true);
        sessionRepo.save(session);

        return ResponseEntity.ok(Map.of(
                "token", token,
                "tenantId", tenant.getId(),
                "role", tenant.getRole()
        ));
    }

    // -------------------- PASSWORD RESET --------------------
    @PostMapping("/request-password-reset")
    public ResponseEntity<?> requestPasswordReset(@RequestBody Map<String, String> body) {
        Tenant tenant = tenantRepo.findByEmail(body.get("email").toLowerCase())
                .orElseThrow(() -> new RuntimeException("User not found"));

        sendOtp(tenant.getEmail(), tenant.getId(), "PASSWORD_RESET");
        return ResponseEntity.ok(Map.of("message", "Reset OTP sent"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        UUID tenantId = UUID.fromString(body.get("tenantId"));
        String password = body.get("password");

        Tenant tenant = tenantRepo.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        tenant.setPasswordHash(encoder.encode(password));
        tenantRepo.save(tenant);

        return ResponseEntity.ok(Map.of("message", "Password updated"));
    }

    // -------------------- OTP SENDER --------------------
    private void sendOtp(String email, UUID tenantId, String type) {
        String code = String.format("%06d", random.nextInt(1_000_000));

        Otp otp = new Otp();
        otp.setTenantId(tenantId);
        otp.setCode(code);
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        otp.setUsed(false);
        otp.setType(type);
        otpRepo.save(otp);

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(email);
        msg.setSubject("Your verification code");
        msg.setText("Your OTP is: " + code);
        mailSender.send(msg);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        // Extract token from Authorization header
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Missing or invalid Authorization header"));
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid token"));
        }

        String jti = jwtUtil.extractJti(token);

        // Deactivate session / token in your DB
        sessionRepo.deactivateByJti(jti);

        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }


    // admin api only backed access
    @PostMapping("/admin/create-backend")
    public ResponseEntity<?> createAdminBackend(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email and password are required"));
        }

        email = email.toLowerCase().trim();

        if (adminRepo.findByEmail(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Admin already exists"));
        }

        AdminUser admin = new AdminUser();
        admin.setEmail(email);
        admin.setPasswordHash(encoder.encode(password));
        admin.setActive(true);

        admin = adminRepo.save(admin);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Admin created in backend",
                "adminId", admin.getId()
        ));
    }




}
