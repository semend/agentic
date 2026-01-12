package ke.co.whatsappai.agentic.entity;


import jakarta.persistence.*;
import ke.co.whatsappai.agentic.dto.LoginableUser;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "wa_admin_user")
public class AdminUser extends BaseEntity implements LoginableUser { // <-- implements interface

    @Column(nullable = false, unique = true)
    private String email;  // login identifier

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private boolean active = true;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // -------------------- Lifecycle Hooks --------------------
    @PrePersist
    protected void onCreate() {
        super.generateId();
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // -------------------- LoginableUser Implementation --------------------
    @Override
    public UUID getId() {
        return super.getId();
    }

    @Override
    public String getEmail() {
        return this.email; // Admin logs in via email
    }

    @Override
    public boolean isActiveOrVerified() {
        return this.active;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
