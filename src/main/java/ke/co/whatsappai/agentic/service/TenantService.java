package ke.co.whatsappai.agentic.service;

import ke.co.whatsappai.agentic.entity.Tenant;
import ke.co.whatsappai.agentic.entity.TenantProfile;
import ke.co.whatsappai.agentic.repository.TenantProfileRepository;
import ke.co.whatsappai.agentic.repository.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class TenantService {

    private final TenantRepository tenantRepo;
    private final TenantProfileRepository profileRepo;

    public TenantService(TenantRepository tenantRepo,
                         TenantProfileRepository profileRepo) {
        this.tenantRepo = tenantRepo;
        this.profileRepo = profileRepo;
    }

    // --------------------
    // GET TENANT INFO BY EMAIL (legacy)
    // --------------------
    @Transactional(readOnly = true)
    public Tenant getTenantInfoByEmail(String email) {
        return tenantRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
    }

    // --------------------
    // GET TENANT INFO BY ID (preferred)
    // --------------------
    @Transactional(readOnly = true)
    public Tenant getTenantInfoById(String tenantId) {
        UUID id = UUID.fromString(tenantId);
        return tenantRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
    }

    // --------------------
    // UPDATE TENANT INFO BY EMAIL (legacy)
    // --------------------
    public Tenant updateTenantInfoByEmail(String email, Tenant updates) {
        Tenant tenant = tenantRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));

        return updateSafeFields(tenant, updates);
    }

    // --------------------
    // UPDATE TENANT INFO BY ID (preferred)
    // --------------------
    public Tenant updateTenantInfoById(String tenantId, Tenant updates) {
        UUID id = UUID.fromString(tenantId);
        Tenant tenant = tenantRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));

        return updateSafeFields(tenant, updates);
    }

    // --------------------
    // COMMON SAFE UPDATE LOGIC
    // --------------------
    private Tenant updateSafeFields(Tenant tenant, Tenant updates) {
        if (updates.getUsername() != null && !updates.getUsername().isBlank()) {
            tenant.setUsername(updates.getUsername());
        }

        if (updates.getOrganizationName() != null) {
            tenant.setOrganizationName(updates.getOrganizationName());
        }

        if (updates.getPhone() != null) {
            tenant.setPhone(updates.getPhone());
        }

        return tenantRepo.save(tenant);
    }

    // --------------------
    // REGISTER TENANT PROFILE BY EMAIL (legacy)
    // --------------------
    public TenantProfile registerProfileByEmail(String email, String phone, String companyName) {
        Tenant tenant = tenantRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        return createProfile(tenant, phone, companyName);
    }

    // --------------------
    // REGISTER TENANT PROFILE BY ID (preferred)
    // --------------------
    public TenantProfile registerProfileById(String tenantId, String phone, String companyName) {
        UUID id = UUID.fromString(tenantId);
        Tenant tenant = tenantRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        return createProfile(tenant, phone, companyName);
    }

    // --------------------
    // GET TENANT PROFILE BY ID
    // --------------------
    @Transactional(readOnly = true)
    public TenantProfile getProfileById(String tenantId) {
        UUID id = UUID.fromString(tenantId);
        return profileRepo.findByTenantId(id)
                .orElseThrow(() -> new IllegalStateException("Tenant profile not found"));
    }

    // --------------------
    // INTERNAL: CREATE PROFILE
    // --------------------
    private TenantProfile createProfile(Tenant tenant, String phone, String companyName) {
        UUID tenantId = tenant.getId();

        // Prevent duplicate profile
        profileRepo.findByTenantId(tenantId).ifPresent(p -> {
            throw new IllegalStateException("Tenant profile already exists");
        });

        // Prevent duplicate phone
        if (profileRepo.findByPhone(phone).isPresent()) {
            throw new IllegalStateException("Phone number already registered");
        }

        TenantProfile profile = new TenantProfile();
        profile.setTenantId(tenantId);
        profile.setPhone(phone);
        profile.setCompanyName(companyName);
        profile.setApiKey(generateLegacyApiKey());

        return profileRepo.save(profile);
    }

    // --------------------
    // INTERNAL: API KEY GENERATION
    // --------------------
    private String generateLegacyApiKey() {
        return "wa_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 32);
    }
}
