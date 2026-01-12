package ke.co.whatsappai.agentic.controller;

import jakarta.validation.Valid;
import ke.co.whatsappai.agentic.dto.TenantSubscriptionUpdateDTO;
import ke.co.whatsappai.agentic.entity.Tenant;
import ke.co.whatsappai.agentic.entity.TenantSubscription;
import ke.co.whatsappai.agentic.service.AdminTenantService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(value = "/api/admin", produces = MediaType.APPLICATION_JSON_VALUE)
public class AdminTenantController {

    private final AdminTenantService adminService;

    public AdminTenantController(AdminTenantService adminService) {
        this.adminService = adminService;
    }

    // ---------------------------------------------------------------------
    // TENANT MANAGEMENT
    // ---------------------------------------------------------------------

    // Get paginated list of all tenants
    @GetMapping("/tenants")
    public ResponseEntity<Page<Tenant>> getAllTenants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminService.getAllTenants(PageRequest.of(page, size)));
    }

    // Get a single tenant
    @GetMapping("/tenants/{tenantId}")
    public ResponseEntity<Tenant> getTenant(@PathVariable String tenantId) {
        UUID id = UUID.fromString(tenantId);
        return ResponseEntity.ok(adminService.getTenant(id));
    }

    // Update a tenant (safe fields)
    @PutMapping("/tenants/{tenantId}")
    public ResponseEntity<Tenant> updateTenant(
            @PathVariable String tenantId,
            @Valid @RequestBody Tenant updates
    ) {
        UUID id = UUID.fromString(tenantId);
        return ResponseEntity.ok(adminService.updateTenant(id, updates));
    }

    // Activate tenant
    @PutMapping("/tenants/{tenantId}/activate")
    public ResponseEntity<Void> activateTenant(@PathVariable String tenantId) {
        adminService.activateTenant(UUID.fromString(tenantId));
        return ResponseEntity.noContent().build();
    }

    // Deactivate tenant
    @PutMapping("/tenants/{tenantId}/deactivate")
    public ResponseEntity<Void> deactivateTenant(@PathVariable String tenantId) {
        adminService.deactivateTenant(UUID.fromString(tenantId));
        return ResponseEntity.noContent().build();
    }

    // ---------------------------------------------------------------------
    // SUBSCRIPTION MANAGEMENT
    // ---------------------------------------------------------------------

    // Get all subscriptions (paginated)
    @GetMapping("/subscriptions")
    public ResponseEntity<Page<TenantSubscription>> getAllSubscriptions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminService.getAllSubscriptions(PageRequest.of(page, size)));
    }

    // Get subscription by ID
    @GetMapping("/subscriptions/{subscriptionId}")
    public ResponseEntity<TenantSubscription> getSubscription(@PathVariable String subscriptionId) {
        UUID id = UUID.fromString(subscriptionId);
        return ResponseEntity.ok(adminService.getSubscription(id));
    }

    // Get subscriptions for a specific tenant
    @GetMapping("/tenants/{tenantId}/subscriptions")
    public ResponseEntity<Page<TenantSubscription>> getSubscriptionsByTenant(
            @PathVariable String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UUID id = UUID.fromString(tenantId);
        return ResponseEntity.ok(adminService.getSubscriptionsByTenant(id, PageRequest.of(page, size)));
    }

    // Update subscription
    @PutMapping("/subscriptions/{subscriptionId}")
    public ResponseEntity<TenantSubscription> updateSubscription(
            @PathVariable String subscriptionId,
            @Valid @RequestBody TenantSubscriptionUpdateDTO dto
    ) {
        UUID id = UUID.fromString(subscriptionId);
        return ResponseEntity.ok(adminService.updateSubscription(id, dto));
    }

    // Delete subscription
    @DeleteMapping("/subscriptions/{subscriptionId}")
    public ResponseEntity<Void> deleteSubscription(@PathVariable String subscriptionId) {
        UUID id = UUID.fromString(subscriptionId);
        adminService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }
}
