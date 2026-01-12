package ke.co.whatsappai.agentic.service;

import ke.co.whatsappai.agentic.dto.TenantSubscriptionDTO;
import ke.co.whatsappai.agentic.dto.TenantSubscriptionUpdateDTO;
import ke.co.whatsappai.agentic.entity.TenantSubscription;
import ke.co.whatsappai.agentic.repository.TenantSubscriptionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

@Service
public class TenantSubscriptionService {

    private final TenantSubscriptionRepository repository;
    private final Path logoUploadDir = Path.of("uploads/logos"); // adjust as needed

    public TenantSubscriptionService(TenantSubscriptionRepository repository) {
        this.repository = repository;
        try {
            Files.createDirectories(logoUploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create logo upload directory", e);
        }
    }

    // --- Single subscription creation ---
    public TenantSubscription createSubscriptionFromDTO(UUID tenantId, TenantSubscriptionDTO dto, MultipartFile logoFile) {
        TenantSubscription subscription = mapDTOToEntity(tenantId, dto, logoFile);
        return repository.save(subscription);
    }

    // --- Bulk subscription creation ---
    public List<TenantSubscription> createMultiple(UUID tenantId, List<TenantSubscriptionDTO> dtos, List<MultipartFile> logos) {
        return IntStream.range(0, dtos.size())
                .mapToObj(i -> {
                    MultipartFile logo = (logos != null && logos.size() > i) ? logos.get(i) : null;
                    return createSubscriptionFromDTO(tenantId, dtos.get(i), logo);
                })
                .toList();
    }

    // --- Paginated retrieval ---
    public Page<TenantSubscription> getMySubscriptionsPaginated(UUID tenantId, Pageable pageable) {
        return repository.findByTenantId(tenantId, pageable);
    }

    // --- Single subscription retrieval ---
    public TenantSubscription getSubscription(UUID tenantId, UUID id) {
        return repository.findById(id)
                .filter(s -> s.getTenantId().equals(tenantId))
                .orElseThrow(() -> new RuntimeException("Subscription not found or access denied"));
    }

    // --- Delete subscription ---
    public void deleteSubscription(UUID tenantId, UUID id) {
        repository.deleteByIdAndTenantId(id, tenantId);
    }

    // --- Update subscription ---
    public TenantSubscription updateSubscription(UUID tenantId, UUID id, TenantSubscriptionUpdateDTO dto) {
        TenantSubscription existing = getSubscription(tenantId, id);

        if (dto.getTenantCallbackUrl() != null) existing.setEndpoint(dto.getTenantCallbackUrl());
        if (dto.getLogoUrl() != null) existing.setLogoUrl(dto.getLogoUrl());
        if (dto.getRequestFieldsJson() != null) existing.setRequestFieldsJson(dto.getRequestFieldsJson());
        if (dto.getResponseFieldsJson() != null) existing.setResponseFieldsJson(dto.getResponseFieldsJson());
        if (dto.getAuthType() != null) existing.setAuthType(dto.getAuthType());
        if (dto.getBodyTemplateJson() != null) existing.setBodyTemplateJson(dto.getBodyTemplateJson());
        if (dto.getIndustry() != null) existing.setIndustry(dto.getIndustry());
        if (dto.getActive() != null) existing.setActive(dto.getActive());

        return repository.save(existing);
    }

    // --- Helper: map DTO to Entity ---
    private TenantSubscription mapDTOToEntity(UUID tenantId, TenantSubscriptionDTO dto, MultipartFile logoFile) {
        TenantSubscription subscription = new TenantSubscription();
        subscription.setTenantId(tenantId);
        subscription.setOrganizationName(dto.getOrganizationName());
        subscription.setPhone(dto.getPhone());
        subscription.setEndpoint(dto.getTenantCallbackUrl());
        subscription.setAuthType(dto.getAuthType() != null ? dto.getAuthType() : "bearer");
        subscription.setBodyTemplateJson(dto.getBodyTemplateJson());
        subscription.setRequestFieldsJson(dto.getRequestFieldsJson());
        subscription.setResponseFieldsJson(dto.getResponseFieldsJson());
        subscription.setIndustry(dto.getIndustry());
        subscription.setActive(true);

        if (logoFile != null && !logoFile.isEmpty()) {
            String filename = UUID.randomUUID() + "-" + logoFile.getOriginalFilename();
            Path target = logoUploadDir.resolve(filename);
            try {
                Files.copy(logoFile.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
                subscription.setLogoUrl("/uploads/logos/" + filename);
            } catch (IOException e) {
                throw new RuntimeException("Failed to save logo file", e);
            }
        }

        return subscription;
    }
}
