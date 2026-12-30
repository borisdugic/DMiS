package rs.reservations.common;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;
import java.util.Set;

/**
 * Prijavljeni korisnik, pročitan iz JWT tokena.
 * Servisi NE zovu user-service da bi saznali ko je korisnik – sve što im treba je u tokenu.
 */
public record CurrentUser(Long id, String username, String fullName, String email, Set<String> roles, String token) {

    public static CurrentUser get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new UnauthorizedException("Korisnik nije prijavljen");
        }
        Jwt jwt = jwtAuthentication.getToken();
        Object uid = jwt.getClaims().get("uid");
        List<String> roles = jwt.getClaimAsStringList("roles");
        return new CurrentUser(
                uid instanceof Number n ? n.longValue() : null,
                jwt.getSubject(),
                jwt.getClaimAsString("name"),
                jwt.getClaimAsString("email"),
                roles == null ? Set.of() : Set.copyOf(roles),
                jwt.getTokenValue());
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    public boolean hasAnyRole(String... wanted) {
        for (String role : wanted) {
            if (roles.contains(role)) {
                return true;
            }
        }
        return false;
    }
}
