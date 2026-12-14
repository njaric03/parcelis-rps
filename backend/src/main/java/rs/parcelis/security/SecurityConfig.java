package rs.parcelis.security;

import java.util.List;
import java.util.Map;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/** Koja uloga sme da pozove koju adresu. Čiji je predmet proverava CaseFileService. */
@Configuration
public class SecurityConfig {
    private static final String ANALYST = "analyst";
    private static final String REVIEWER = "reviewer";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Token stiže u zaglavlju svakog zahteva, pa sesija, kolačići i CSRF zaštita nisu potrebni.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        // Neočekivanu grešku Spring prosleđuje na /error; bez ovoga bi stigla kao 403 umesto 500.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole(ANALYST, REVIEWER)
                        .requestMatchers("/api/case-files/*/approve", "/api/case-files/*/return-for-changes")
                                .hasRole(REVIEWER)
                        .requestMatchers("/api/**").hasRole(ANALYST)
                        .anyRequest().denyAll())
                .oauth2ResourceServer(server -> server
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    private static JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(SecurityConfig::readRoles);
        return converter;
    }

    /** Keycloak uloge šalje u polju realm_access.roles, a Spring ih očekuje sa prefiksom ROLE_. */
    private static List<GrantedAuthority> readRoles(Jwt token) {
        Map<String, List<String>> realmAccess = token.getClaim("realm_access");
        return realmAccess.get("roles").stream()
                .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }
}
