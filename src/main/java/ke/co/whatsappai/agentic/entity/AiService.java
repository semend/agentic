package ke.co.whatsappai.agentic.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Entity
@Table(
        name = "wa_ai_service",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"tenantId", "slug"}),
                @UniqueConstraint(columnNames = "apiKey")
        }
)
public class AiService {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID  id;

    @Column(nullable = false)
    private UUID  tenantId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 100)
    private String slug; // URL-safe unique ID per tenant

    @Column(nullable = false)
    private String endpoint;

    @Column(length = 200)
    private String businessName;

    @Column(length = 200)
    private String industry;

    @Column(length = 10)
    private String method = "POST";

    @Column(length = 20)
    private String authType = "bearer";  // bearer, basic, none

    @Column(length = 500)
    private String authToken;

    // JSON fields
    @Column(columnDefinition = "TEXT")
    private String requestFields;

    @Column(columnDefinition = "TEXT")
    private String responseMapping;

    @Column(columnDefinition = "TEXT")
    private String replyTemplate;

    @Column(columnDefinition = "TEXT")
    private String headers;

    @Column(columnDefinition = "TEXT")
    private String body;

    @Column(nullable = false, unique = true, length = 64)
    private String apiKey;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // -----------------------
    // Extended fields
    // -----------------------
    @Column(length = 50)
    private String aiMode; // e.g., "assistant", "chat", "agentic"

    @Column(length = 50)
    private String sla; // e.g., "standard", "premium"

    private String priority;

    @Column(length = 20)
    private String environment = "SANDBOX";

    @ElementCollection
    @CollectionTable(name = "wa_service_channels",
            joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "channel")
    private List<String> channels; // e.g., ["whatsapp", "sms", "email"]

    @Column(length = 100)
    private String webhookUrl; // Optional override if needed

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();

        if (this.id == null) {
            this.id = UUID.randomUUID();
        }

        if (this.apiKey == null || this.apiKey.isBlank()) {
            this.apiKey = "wa_" + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 32);
        }

        if (this.slug == null || this.slug.isBlank()) {
            this.slug = name
                    .toLowerCase()
                    .replaceAll("[^a-z0-9]", "-")
                    .replaceAll("-+", "-")
                    .replaceAll("^-|-$", "");
        }

        if (this.webhookUrl == null || this.webhookUrl.isBlank()) {
            this.webhookUrl = "https://wa.yourdomain.co.ke/webhook/" + this.apiKey;
        }
    }

    public boolean hasCustomBody() {
        return body != null && !body.trim().isEmpty();
    }
}
