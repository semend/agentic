package ke.co.whatsappai.agentic.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.UUID;

/**
 * Represents the authenticated tenant.
 * Can be returned from your JWT filter after authentication.
 */
@Getter
public class TenantPrincipal implements UserDetails {

    private final UUID tenantId;
    private final String username; // optional
    private final String email;    // optional

    public TenantPrincipal(UUID tenantId, String username, String email) {
        this.tenantId = tenantId;
        this.username = username;
        this.email = email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null; // no roles for now
    }

    @Override
    public String getPassword() {
        return null; // password not needed here
    }

    @Override
    public String getUsername() {
        return username != null ? username : email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
