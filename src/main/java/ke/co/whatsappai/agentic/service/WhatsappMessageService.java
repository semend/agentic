package ke.co.whatsappai.agentic.service;


import ke.co.whatsappai.agentic.entity.Tenant;
import ke.co.whatsappai.agentic.entity.TenantProfile;
import ke.co.whatsappai.agentic.repository.TenantProfileRepository;
import ke.co.whatsappai.agentic.repository.TenantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WhatsappMessageService {

    private static final Logger log = LoggerFactory.getLogger(WhatsappMessageService.class);

    private final TenantProfileRepository profileRepo;
    private final TenantRepository tenantRepo;

    public WhatsappMessageService(
            TenantProfileRepository profileRepo,
            TenantRepository tenantRepo
    ) {
        this.profileRepo = profileRepo;
        this.tenantRepo = tenantRepo;
    }

    /**
     * ✅ REAL entry point (used later by WhatsApp webhook)
     */
    public void processIncomingMessage(String phone, String message) {

        Tenant tenant = resolveTenantByPhone(phone);

        log.info("📩 WhatsApp message received");
        log.info("TenantId={} Email={} Phone={}",
                tenant.getId(), tenant.getEmail(), phone);
        log.info("Message={}", message);

        // 🔜 Next phases
        // - Intent detection
        // - AI interpretation
        // - Route to tenant endpoint
    }

    /**
     * 🧪 MOCK entry point (OPTION 1)
     * Use this to test flows WITHOUT WhatsApp or Meta APIs
     */
    public void mockIncomingMessage(Long tenantId, String message) {

        Tenant tenant = (Tenant) tenantRepo.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));

        log.info("🧪 MOCK WhatsApp message");
        log.info("TenantId={} Email={}", tenant.getId(), tenant.getEmail());
        log.info("Message={}", message);

        // 🔜 Same pipeline as real messages
        // (this is the whole point of mocking)
        // processIntent(tenant, message);
    }

    /**
     * 🔒 Single responsibility: tenant resolution
     * Strong foundation for future tenantId-based lookups
     */
    private Tenant resolveTenantByPhone(String phone) {

        TenantProfile profile = profileRepo.findByPhone(phone)
                .orElseThrow(() ->
                        new IllegalArgumentException("Unknown WhatsApp number: " + phone));

        return tenantRepo.findById(profile.getTenantId())
                .orElseThrow(() ->
                        new IllegalStateException("Tenant not found for profile"));
    }
}
