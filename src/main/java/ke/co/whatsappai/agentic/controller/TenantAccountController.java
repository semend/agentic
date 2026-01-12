package ke.co.whatsappai.agentic.controller;

import ke.co.whatsappai.agentic.config.JwtUtil;
import ke.co.whatsappai.agentic.dto.TenantDTO;
import ke.co.whatsappai.agentic.entity.Tenant;
import ke.co.whatsappai.agentic.service.TenantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
public class TenantAccountController {

    private final TenantService tenantService;
    private final JwtUtil jwtUtil;

    public TenantAccountController(TenantService tenantService, JwtUtil jwtUtil) {
        this.tenantService = tenantService;
        this.jwtUtil = jwtUtil;
    }

    // --------------------
    // GET ACCOUNT INFO
    // --------------------
    @GetMapping
    public ResponseEntity<Tenant> getAccount(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            String token = authHeader.substring(7); // remove "Bearer "
            String tenantId = jwtUtil.extractUserId(token); // tenantId from JWT
            Tenant tenant = tenantService.getTenantInfoById(tenantId);
           // tenant.setPasswordHash(null); // hide password hash
            System.out.println("tenant data id: " +tenant);

            tenant.getEmail();
            tenant.getOrganizationName();
            String resp = ResponseEntity.ok(tenant).toString();
            System.out.println("ResponseEntity.ok(tenant) resp;"
                    +resp);
            return ResponseEntity.ok(tenant);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    // --------------------
    // UPDATE ACCOUNT INFO
    // --------------------
    @PutMapping
    public ResponseEntity<Tenant> updateAccount(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Tenant updated) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            String token = authHeader.substring(7);
            String tenantId = jwtUtil.extractUserId(token);
            Tenant tenant = tenantService.updateTenantInfoById(tenantId, updated);
            tenant.setPasswordHash(null); // hide password hash
            return ResponseEntity.ok(tenant);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
