package rs.reservations.common;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
import java.util.List;

/**
 * Podešavanja zajednička za sve servise (prefiks "platform" u application.yml).
 */
@ConfigurationProperties("platform")
public record PlatformProperties(@DefaultValue Jwt jwt, @DefaultValue Security security) {

    /**
     * @param secret Base64 tajni ključ (najmanje 32 bajta) – ISTI u svim servisima i gateway-u
     * @param issuer ko izdaje token; servisi odbijaju token drugog izdavača
     * @param ttl    koliko dugo token važi
     */
    public record Jwt(String secret,
                      @DefaultValue("reservations-platform") String issuer,
                      @DefaultValue("2h") Duration ttl) {
    }

    /**
     * @param publicPaths putanje kojima se pristupa bez tokena (npr. /api/v1/auth/**)
     */
    public record Security(@DefaultValue List<String> publicPaths) {
    }
}
