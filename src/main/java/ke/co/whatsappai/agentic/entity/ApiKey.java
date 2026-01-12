package ke.co.whatsappai.agentic.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "wa_api_key")
public class ApiKey extends BaseEntity {

    @Column(nullable = false)
    private UUID tenantId;

    @Column(nullable = false, unique = true, length = 100)
    private String platformApiKey;

    @Column(length = 200)
    private String name = "Default Key";

    @Column(nullable = false)
    private String environment; // SANDBOX | PROD

    @Column(nullable = false)
    private String scope = "WRITE"; // READ | WRITE | ADMIN

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        super.generateId();
        createdAt = LocalDateTime.now();
        if (platformApiKey == null) {
            platformApiKey = "pk_" + UUID.randomUUID().toString().replace("-", "").substring(0, 32);
        }
    }
}