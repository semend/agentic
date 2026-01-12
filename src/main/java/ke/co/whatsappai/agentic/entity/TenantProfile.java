package ke.co.whatsappai.agentic.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.UUID;

@Data
@Entity
@Table(name = "wa_tenant_profile")
public class TenantProfile extends BaseEntity {

    @Column(nullable = false)
    private UUID tenantId; // matches Tenant.id type

    @Column(unique = true)
    private String phone;

    private String companyName;

    @Column(unique = true, length = 32)
    private String apiKey;
}
