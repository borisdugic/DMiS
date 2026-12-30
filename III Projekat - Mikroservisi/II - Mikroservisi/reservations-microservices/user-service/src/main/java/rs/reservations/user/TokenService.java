package rs.reservations.user;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import rs.reservations.common.PlatformProperties;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/**
 * Pravi JWT. Sve što drugi servisi treba da znaju o korisniku ide u claim-ove,
 * pa oni ne moraju da zovu user-service pri svakom zahtevu.
 */
@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final PlatformProperties properties;
    private final Clock clock;

    public TokenService(JwtEncoder encoder, PlatformProperties properties, Clock clock) {
        this.encoder = encoder;
        this.properties = properties;
        this.clock = clock;
    }

    public UserDtos.TokenResponse issue(AppUser user) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(properties.jwt().ttl());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.jwt().issuer())
                .subject(user.getUsername())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("uid", user.getId())
                .claim("name", user.getFullName())
                .claim("email", user.getEmail())
                .claim("roles", List.of(user.getRole().name()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new UserDtos.TokenResponse(token, "Bearer", properties.jwt().ttl().toSeconds());
    }
}
