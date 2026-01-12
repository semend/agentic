package ke.co.whatsappai.agentic.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "wa_otp")
public class Otp extends BaseEntity {

    @Column(nullable = false)
    private UUID tenantId;

    private String code;
    private LocalDateTime expiresAt;
    private boolean used;

    @Column(length = 50)
    private String type; // EMAIL_VERIFICATION | PASSWORD_RESET
}
