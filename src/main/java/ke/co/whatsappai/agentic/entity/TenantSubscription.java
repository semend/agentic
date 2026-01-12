package ke.co.whatsappai.agentic.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@Table(name = "wa_tenant_subscriptions", uniqueConstraints = {
        @UniqueConstraint(columnNames = "phone"),
        @UniqueConstraint(columnNames = "apiKey")
})
public class TenantSubscription extends BaseEntity {

    // raw FK — matches Tenant.id
    @Column(nullable = false)
    private UUID tenantId;

    private String organizationName;

    @Column(unique = true)
    private String phone;                    // WhatsApp number

    @Column(unique = true)
    private String phoneNumberId;            // Meta’s phone_number_id

    private String whatsappToken;

    private String logoUrl;                  // Optional
    private String endpoint;                 // Tenant callback URL
    private String authType = "bearer";      // bearer, basic, none
    private String authToken;                // Token or credentials if authType != none
    private String headersJson;              // e.g. {"Authorization": "Bearer {{token}}"}
    private String bodyTemplateJson;         // e.g. {"query": "{{message}}", "account": "{{from}}"}

    @Column(columnDefinition = "TEXT")
    private String replyTemplate;            // Template for AI response back to customer

    @Column(unique = true)
    private String apiKey;                   // wa_xxx

    @Column(length = 100, nullable = false)
    private String industry;

    private boolean active = true;
    private LocalDateTime subscribedAt;
    private LocalDateTime updatedAt;

    @Column(columnDefinition = "TEXT")
    private String requestFieldsJson;        // [{id, key, source}]

    @Column(columnDefinition = "TEXT")
    private String responseFieldsJson;       // [{id, key}]

    @Column(nullable = false, length = 32)
    private String webhookSecret;

    @PrePersist
    protected void onCreate() {
        super.generateId();
        LocalDateTime now = LocalDateTime.now();
        subscribedAt = now;
        updatedAt = now;

        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = "wa_" + UUID.randomUUID().toString().replace("-", "").substring(0, 32);
        }

        if (webhookSecret == null || webhookSecret.isEmpty()) {
            webhookSecret = "wh_" + UUID.randomUUID().toString().replace("-", "").substring(0, 32);
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
