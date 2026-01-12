package ke.co.whatsappai.agentic.dto;

import jakarta.persistence.*;
import ke.co.whatsappai.agentic.entity.BaseEntity;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data

public class TenantDTO  { // <-- implement interface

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


}
