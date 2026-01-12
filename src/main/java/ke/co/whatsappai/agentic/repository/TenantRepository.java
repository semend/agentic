package ke.co.whatsappai.agentic.repository;

import ke.co.whatsappai.agentic.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    Optional<Tenant> findByEmail(String email);

    Optional<Tenant> findByUsername(String username);

    Optional<Object> findById(Long tenantId);
}
