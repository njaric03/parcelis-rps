package rs.parcelis.security;

import org.springframework.security.oauth2.jwt.Jwt;

/** Prijavljeni korisnik, pročitan iz Keycloak tokena. */
public record CurrentUser(String username, String name) {
    public static CurrentUser from(Jwt token) {
        return new CurrentUser(token.getClaimAsString("preferred_username"), token.getClaimAsString("name"));
    }
}
