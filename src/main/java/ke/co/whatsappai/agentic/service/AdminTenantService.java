package ke.co.whatsappai.agentic.service;

import ke.co.whatsappai.agentic.dto.TenantSubscriptionUpdateDTO;
import ke.co.whatsappai.agentic.entity.Tenant;
import ke.co.whatsappai.agentic.entity.TenantSubscription;
import ke.co.whatsappai.agentic.repository.TenantRepository;
import ke.co.whatsappai.agentic.repository.TenantSubscriptionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class AdminTenantService {

    private final TenantRepository tenantRepo;
    private final TenantSubscriptionRepository subscriptionRepo;

    public AdminTenantService(
            TenantRepository tenantRepo,
            TenantSubscriptionRepository subscriptionRepo
    ) {
        this.tenantRepo = tenantRepo;
        this.subscriptionRepo = subscriptionRepo;
    }

    // ---------------------------------------------------------------------
    // TENANT MANAGEMENT
    // ---------------------------------------------------------------------

    // List all tenants (paginated)
    @Transactional(readOnly = true)
    public Page<Tenant> getAllTenants(Pageable pageable) {
        return tenantRepo.findAll(pageable);
    }

    // View a single tenant
    @Transactional(readOnly = true)
    public Tenant getTenant(UUID tenantId) {
        return tenantRepo.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
    }

    // Update tenant info (safe fields)
    public Tenant updateTenant(UUID tenantId, Tenant updates) {
        Tenant tenant = getTenant(tenantId);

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

    // Deactivate tenant
    public void deactivateTenant(UUID tenantId) {
        Tenant tenant = getTenant(tenantId);
        tenant.setEmailVerified(false);
        tenantRepo.save(tenant);
    }

    // Activate tenant
    public void activateTenant(UUID tenantId) {
        Tenant tenant = getTenant(tenantId);
        tenant.setEmailVerified(true);
        tenantRepo.save(tenant);
    }

    // ---------------------------------------------------------------------
    // SUBSCRIPTION MANAGEMENT
    // ---------------------------------------------------------------------

    // List all subscriptions (paginated)
    @Transactional(readOnly = true)
    public Page<TenantSubscription> getAllSubscriptions(Pageable pageable) {
        return subscriptionRepo.findAll(pageable);
    }

    // View subscription by subscription ID
    @Transactional(readOnly = true)
    public TenantSubscription getSubscription(UUID subscriptionId) {
        return subscriptionRepo.findById(subscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
    }

    // View all subscriptions of a tenant
    @Transactional(readOnly = true)
    public Page<TenantSubscription> getSubscriptionsByTenant(UUID tenantId, Pageable pageable) {
        return subscriptionRepo.findByTenantId(tenantId, pageable);
    }

    // Update subscription
    public TenantSubscription updateSubscription(UUID subscriptionId, TenantSubscriptionUpdateDTO dto) {
        TenantSubscription subscription = getSubscription(subscriptionId);

        if (dto.getTenantCallbackUrl() != null) subscription.setEndpoint(dto.getTenantCallbackUrl());
        if (dto.getLogoUrl() != null) subscription.setLogoUrl(dto.getLogoUrl());
        if (dto.getRequestFieldsJson() != null) subscription.setRequestFieldsJson(dto.getRequestFieldsJson());
        if (dto.getResponseFieldsJson() != null) subscription.setResponseFieldsJson(dto.getResponseFieldsJson());
        if (dto.getAuthType() != null) subscription.setAuthType(dto.getAuthType());
        if (dto.getBodyTemplateJson() != null) subscription.setBodyTemplateJson(dto.getBodyTemplateJson());
        if (dto.getIndustry() != null) subscription.setIndustry(dto.getIndustry());
        if (dto.getActive() != null) subscription.setActive(dto.getActive());

        return subscriptionRepo.save(subscription);
    }

    // Delete subscription
    public void deleteSubscription(UUID subscriptionId) {
        if (!subscriptionRepo.existsById(subscriptionId)) {
            throw new IllegalArgumentException("Subscription not found");
        }
        subscriptionRepo.deleteById(subscriptionId);
    }
}
