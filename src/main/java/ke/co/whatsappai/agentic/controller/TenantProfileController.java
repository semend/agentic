package ke.co.whatsappai.agentic.controller;

import ke.co.whatsappai.agentic.entity.Tenant;
import ke.co.whatsappai.agentic.service.TenantService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/tenant")
public class TenantProfileController {

    private final TenantService tenantService;

    public TenantProfileController(TenantService tenantService) {
        this.tenantService = tenantService;
    }
}


