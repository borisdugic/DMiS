package rs.reservations.common;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public final class JwtKeys {

    private JwtKeys() {
    }

    /** Pravi HMAC-SHA256 ključ iz Base64 teksta iz konfiguracije. */
    public static SecretKey fromBase64(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("Nije podešen platform.jwt.secret");
        }
        byte[] bytes = Base64.getDecoder().decode(secret);
        if (bytes.length < 32) {
            throw new IllegalStateException("platform.jwt.secret mora imati najmanje 32 bajta (256 bita)");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
