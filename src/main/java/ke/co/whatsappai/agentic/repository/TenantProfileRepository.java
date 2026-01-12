package ke.co.whatsappai.agentic.repository;

import ke.co.whatsappai.agentic.entity.TenantProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantProfileRepository extends JpaRepository<TenantProfile, UUID> {

    Optional<TenantProfile> findByPhone(String phone);

    Optional<TenantProfile> findByTenantId(UUID tenantId);

    Optional<TenantProfile> findByApiKey(String apiKey);
}
