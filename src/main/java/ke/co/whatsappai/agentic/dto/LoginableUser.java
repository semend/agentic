package ke.co.whatsappai.agentic.dto;

import java.util.UUID;

/**
 * Interface representing a user that can log in.
 * Implemented by Tenant and AdminUser for unified login handling.
 */
public interface LoginableUser {

    /** Unique identifier for the user (Tenant or AdminUser) */
    UUID getId();

    /** The primary identifier for login: email or username */
    String getEmail();

    /** Hashed password used for authentication */
    String getPasswordHash();

    /** User role, e.g., "TENANT" or "ADMIN" */
    String getRole();

    /** Whether the user is active or verified (Tenant emailVerified or Admin active) */
    boolean isActiveOrVerified();
}
