package ke.co.whatsappai.agentic.repository;

import ke.co.whatsappai.agentic.entity.TenantSubscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantSubscriptionRepository
        extends JpaRepository<TenantSubscription, UUID> {

    List<TenantSubscription> findByTenantId(UUID tenantId);

    Page<TenantSubscription> findByTenantId(UUID tenantId, Pageable pageable);

    Optional<TenantSubscription> findByApiKeyAndTenantId(
            String apiKey,
            UUID tenantId
    );

    Optional<TenantSubscription> findByApiKey(String apiKey);

    void deleteByIdAndTenantId(UUID id, UUID tenantId);

    Optional<TenantSubscription> findByPhoneNumberId(String phoneNumberId);

    Optional<TenantSubscription> findByPhone(String phone);
}
