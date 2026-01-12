package ke.co.whatsappai.agentic.controller;

import jakarta.validation.Valid;
import ke.co.whatsappai.agentic.dto.TenantSubscriptionDTO;
import ke.co.whatsappai.agentic.dto.TenantSubscriptionUpdateDTO;
import ke.co.whatsappai.agentic.entity.TenantSubscription;
import ke.co.whatsappai.agentic.security.TenantPrincipal;
import ke.co.whatsappai.agentic.service.TenantSubscriptionService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(
        value = "/api/subscriptions",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class TenantSubscriptionController {

    private final TenantSubscriptionService service;

    public TenantSubscriptionController(TenantSubscriptionService service) {
        this.service = service;
    }

    // Paginated subscriptions
    @GetMapping("/my")
    public ResponseEntity<Page<TenantSubscription>> getMySubscriptions(
            @AuthenticationPrincipal TenantPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UUID tenantId = principal.getTenantId();
        return ResponseEntity.ok(
                service.getMySubscriptionsPaginated(tenantId, PageRequest.of(page, size))
        );
    }

    // Get single subscription
    @GetMapping("/{id}")
    public ResponseEntity<TenantSubscription> getSubscription(
            @AuthenticationPrincipal TenantPrincipal principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(service.getSubscription(principal.getTenantId(), id));
    }

    // Create single subscription
    @PostMapping(
            value = "/create",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<TenantSubscription> createSubscription(
            @AuthenticationPrincipal TenantPrincipal principal,
            @Valid @RequestPart("data") TenantSubscriptionDTO dto,
            @RequestPart(value = "logo", required = false) MultipartFile logo
    ) {
        return ResponseEntity.ok(
                service.createSubscriptionFromDTO(principal.getTenantId(), dto, logo)
        );
    }

    // Bulk create
    @PostMapping(
            value = "/create-multiple",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<List<TenantSubscription>> createMultiple(
            @AuthenticationPrincipal TenantPrincipal principal,
            @Valid @RequestPart("subscriptions") List<TenantSubscriptionDTO> dtos,
            @RequestPart(value = "logos", required = false) List<MultipartFile> logos
    ) {
        return ResponseEntity.ok(
                service.createMultiple(principal.getTenantId(), dtos, logos)
        );
    }

    // Update subscription
    @PutMapping("/{id}")
    public ResponseEntity<TenantSubscription> updateSubscription(
            @AuthenticationPrincipal TenantPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody TenantSubscriptionUpdateDTO dto
    ) {
        return ResponseEntity.ok(
                service.updateSubscription(principal.getTenantId(), id, dto)
        );
    }

    // Delete subscription
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubscription(
            @AuthenticationPrincipal TenantPrincipal principal,
            @PathVariable UUID id
    ) {
        service.deleteSubscription(principal.getTenantId(), id);
        return ResponseEntity.noContent().build();
    }
}
