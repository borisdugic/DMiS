package rs.reservations.common;

/** Korisnik nije prijavljen ili pogrešna lozinka → 401. */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
