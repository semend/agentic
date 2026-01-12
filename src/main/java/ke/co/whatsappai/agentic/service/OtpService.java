package ke.co.whatsappai.agentic.service;

import ke.co.whatsappai.agentic.entity.Otp;
import ke.co.whatsappai.agentic.entity.Tenant;
import ke.co.whatsappai.agentic.repository.OtpRepository;
import ke.co.whatsappai.agentic.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OtpService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TenantRepository tenantRepo;

    @Autowired
    private OtpRepository otpRepo;

    private final SecureRandom random = new SecureRandom();

    // ------------------------------------------------------------------------
    // SEND OTP TO EMAIL — CREATES TENANT IF NOT EXISTS
    // ------------------------------------------------------------------------
    public void sendOtp(String email) {
        Tenant tenant = tenantRepo.findByEmail(email)
                .orElseGet(() -> {
                    Tenant t = new Tenant();
                    t.setId(UUID.randomUUID());
                    t.setEmail(email);
                    t.setEmailVerified(false);
                    t.setCreatedAt(LocalDateTime.now());
                    t.setUpdatedAt(LocalDateTime.now());
                    return tenantRepo.save(t);
                });

        String code = String.format("%06d", random.nextInt(1_000_000));

        Otp otp = new Otp();
        otp.setId(UUID.randomUUID());
        otp.setTenantId(tenant.getId());
        otp.setCode(code);
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        otp.setUsed(false);
        otpRepo.save(otp);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setFrom("no-reply@whatsappai.co.ke");
        message.setSubject("Your WhatsApp AI Login Code");
        message.setText("""
                Your verification code is:

                %s

                Valid for 10 minutes.
                Built in Kenya
                """.formatted(code));
        mailSender.send(message);
    }

    // ------------------------------------------------------------------------
    // VERIFY OTP AND MARK TENANT EMAIL VERIFIED
    // ------------------------------------------------------------------------
    public String verifyOtp(String email, String code) {
        Tenant tenant = tenantRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));

        UUID tenantUuid = tenant.getId();

        Otp otp = otpRepo.findByTenantIdAndCodeAndUsedFalseAndExpiresAtAfter(
                        tenantUuid, code, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("Invalid or expired code"));

        otp.setUsed(true);
        otpRepo.save(otp);

        tenant.setEmailVerified(true);
        tenantRepo.save(tenant);

        return tenant.getId().toString(); // return tenantId as String for JWT
    }
}
