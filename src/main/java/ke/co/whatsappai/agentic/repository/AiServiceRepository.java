// src/main/java/ke/co/whatsappai/agentic/repository/AiServiceRepository.java
package ke.co.whatsappai.agentic.repository;

import ke.co.whatsappai.agentic.entity.AiService;
import ke.co.whatsappai.agentic.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiServiceRepository extends JpaRepository<AiService, UUID> {

    // --------------------------------
    // BASIC TENANT QUERIES
    // --------------------------------

    List<AiService> findByTenantId(UUID tenantId);

    List<AiService> findByTenantIdAndEnvironment(UUID tenantId, String environment);

    // --------------------------------
    // API KEY LOOKUP (RUNTIME ROUTING)
    // --------------------------------

    // Runtime API key lookup for AiService
    Optional<AiService> findByApiKey(String apiKey);



    // --------------------------------
    // UNIQUENESS & VALIDATION
    // --------------------------------

    boolean existsByTenantIdAndSlugAndEnvironment(
            UUID tenantId,
            String slug,
            String environment
    );

    // --------------------------------
    // ACTIVE SERVICES
    // --------------------------------

    List<AiService> findByTenantIdAndActiveTrue(UUID tenantId);

    List<AiService> findByTenantIdAndEnvironmentAndActiveTrue(
            UUID tenantId,
            String environment
    );

    // --------------------------------
    // DEFAULT / PRIMARY SERVICE (MVP)
    // --------------------------------

    Optional<AiService> findFirstByTenantIdAndEnvironmentAndActiveTrueOrderByCreatedAtDesc(
            UUID tenantId,
            String environment
    );
}
