package ke.co.whatsappai.agentic.repository;

import ke.co.whatsappai.agentic.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {

    List<ApiKey> findByTenantId(UUID tenantId);

    Optional<ApiKey> findByPlatformApiKey(String platformApiKey);
}
