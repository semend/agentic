package ke.co.whatsappai.agentic.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Externalized CORS configuration loaded from application.properties / application.yml
 * prefix: cors.*
 *
 * Example properties:
 * cors.allowed-origin-patterns=http://localhost:3000,http://127.0.0.1:3000,https://your-frontend.com
 * cors.allowed-methods=GET,POST,PUT,PATCH,DELETE,OPTIONS
 * cors.allowed-headers=*
 * cors.exposed-headers=Authorization,Content-Disposition
 * cors.allow-credentials=true
 * cors.max-age=3600
 */
@Configuration
@ConfigurationProperties(prefix = "cors")
public class CorsConfig {

    private List<String> allowedOriginPatterns;
    private List<String> allowedMethods;
    private List<String> allowedHeaders;
    private List<String> exposedHeaders;
    private Boolean allowCredentials;
    private Long maxAge;

    // ── Getters & Setters ────────────────────────────────────────────────────────
    // (required for @ConfigurationProperties binding)

    public List<String> getAllowedOriginPatterns() {
        return allowedOriginPatterns;
    }

    public void setAllowedOriginPatterns(List<String> allowedOriginPatterns) {
        this.allowedOriginPatterns = allowedOriginPatterns;
    }

    public List<String> getAllowedMethods() {
        return allowedMethods;
    }

    public void setAllowedMethods(List<String> allowedMethods) {
        this.allowedMethods = allowedMethods;
    }

    public List<String> getAllowedHeaders() {
        return allowedHeaders;
    }

    public void setAllowedHeaders(List<String> allowedHeaders) {
        this.allowedHeaders = allowedHeaders;
    }

    public List<String> getExposedHeaders() {
        return exposedHeaders;
    }

    public void setExposedHeaders(List<String> exposedHeaders) {
        this.exposedHeaders = exposedHeaders;
    }

    public Boolean getAllowCredentials() {
        return allowCredentials;
    }

    public void setAllowCredentials(Boolean allowCredentials) {
        this.allowCredentials = allowCredentials;
    }

    public Long getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(Long maxAge) {
        this.maxAge = maxAge;
    }

    // ── Bean ─────────────────────────────────────────────────────────────────────

    /**
     * Provides a CorsConfigurationSource bean that Spring Security can use directly.
     * All values come from properties — no hardcoding.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        System.out.println(">>> CORS Source created - Allowed origins: " + allowedOriginPatterns);
        CorsConfiguration config = new CorsConfiguration();

        // Safe defaults only when property is null/empty
        config.setAllowedOriginPatterns(
                allowedOriginPatterns != null && !allowedOriginPatterns.isEmpty()
                        ? allowedOriginPatterns
                        : List.of("http://localhost:3000", "http://127.0.0.1:3000")
        );

        config.setAllowedMethods(
                allowedMethods != null && !allowedMethods.isEmpty()
                        ? allowedMethods
                        : List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        config.setAllowedHeaders(
                allowedHeaders != null && !allowedHeaders.isEmpty()
                        ? allowedHeaders
                        : List.of("*")
        );

        config.setExposedHeaders(
                exposedHeaders != null && !exposedHeaders.isEmpty()
                        ? exposedHeaders
                        : List.of("Authorization", "Content-Disposition")
        );

        config.setAllowCredentials(
                allowCredentials != null ? allowCredentials : true
        );

        config.setMaxAge(
                maxAge != null ? maxAge : 3600L
        );

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}


/*
package ke.co.whatsappai.agentic.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "cors")
public class CorsConfig {

    private List<String> allowedOriginPatterns;
    private List<String> allowedMethods;
    private List<String> allowedHeaders;
    private List<String> exposedHeaders;
    private Boolean allowCredentials;
    private Long maxAge;

    // Getters and setters for all properties (required for @ConfigurationProperties)
    public List<String> getAllowedOriginPatterns() { return allowedOriginPatterns; }
    public void setAllowedOriginPatterns(List<String> allowedOriginPatterns) { this.allowedOriginPatterns = allowedOriginPatterns; }

    public List<String> getAllowedMethods() { return allowedMethods; }
    public void setAllowedMethods(List<String> allowedMethods) { this.allowedMethods = allowedMethods; }

    public List<String> getAllowedHeaders() { return allowedHeaders; }
    public void setAllowedHeaders(List<String> allowedHeaders) { this.allowedHeaders = allowedHeaders; }

    public List<String> getExposedHeaders() { return exposedHeaders; }
    public void setExposedHeaders(List<String> exposedHeaders) { this.exposedHeaders = exposedHeaders; }

    public Boolean getAllowCredentials() { return allowCredentials; }
    public void setAllowCredentials(Boolean allowCredentials) { this.allowCredentials = allowCredentials; }

    public Long getMaxAge() { return maxAge; }
    public void setMaxAge(Long maxAge) { this.maxAge = maxAge; }

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(allowedOriginPatterns);
        config.setAllowedMethods(allowedMethods);
        config.setAllowedHeaders(allowedHeaders);
        config.setExposedHeaders(exposedHeaders);
        config.setAllowCredentials(allowCredentials);
        config.setMaxAge(maxAge);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}*/
