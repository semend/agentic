package ke.co.whatsappai.agentic.entity;

import jakarta.persistence.*;
import ke.co.whatsappai.agentic.dto.LoginableUser;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "wa_tenant")
public class Tenant extends BaseEntity implements LoginableUser { // <-- implement interface

    @Version
    private Long version;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(unique = true, length = 100)
    private String username;   // optional username

    @Column(length = 255)
    private String passwordHash;

    @Column(nullable = false)
    private boolean emailVerified = false;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(length = 200)
    private String organizationName;

    @Column(length = 20)
    private String phone;

    @Column(name = "subscription_plan", length = 50)
    private String plan = "FREE";

    @Column(length = 50)
    private String createdBy = "system";

    @Column(length = 50)
    private String updatedBy = "system";

    @Column(length = 20, nullable = false)
    private String role = "TENANT"; // default role is TENANT

    // -------------------- LIFECYCLE HOOKS --------------------
    @PrePersist
    protected void onCreate() {
        super.generateId();
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (email != null) email = email.toLowerCase();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        updatedBy = "system";
    }

    // -------------------- LoginableUser Implementation --------------------
    @Override
    public UUID getId() {
        return super.getId(); // from BaseEntity
    }

    @Override
    public String getEmail() {
        return this.email; // Tenant uses email to login
    }

    @Override
    public boolean isActiveOrVerified() {
        return this.emailVerified;
    }
}
