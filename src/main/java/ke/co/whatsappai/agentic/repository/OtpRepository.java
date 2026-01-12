package ke.co.whatsappai.agentic.repository;

import ke.co.whatsappai.agentic.entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OtpRepository extends JpaRepository<Otp, UUID> {

    Optional<Otp> findByTenantIdAndCodeAndUsedFalseAndExpiresAtAfter(
            UUID tenantId,
            String code,
            LocalDateTime now
    );

    Optional<Otp> findTopByTenantIdAndUsedFalseOrderByExpiresAtDesc(
            UUID tenantId
    );

    List<Otp> findAllByTenantIdAndUsedFalse(UUID tenantId);

    Optional<Otp> findTopByTenantIdAndUsedFalseAndTypeOrderByExpiresAtDesc(
            UUID tenantId,
            String type
    );

    Optional<Otp> findByTenantIdAndCodeAndUsedFalseAndExpiresAtAfterAndType(
            UUID tenantId,
            String code,
            LocalDateTime now,
            String type
    );
}
