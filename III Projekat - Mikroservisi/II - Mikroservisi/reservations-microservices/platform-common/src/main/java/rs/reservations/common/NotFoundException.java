package rs.reservations.common;

/** Traženi podatak ne postoji → 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String what, Object id) {
        super(what + " sa id=" + id + " ne postoji");
    }
}
