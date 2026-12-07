package rs.reservations.shared;

/** Poslovni izuzeci koje koriste svi moduli. */
public final class Exceptions {

    private Exceptions() { }

    /** Traženi podatak ne postoji → 404. */
    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String what, Object id) {
            super(what + " sa id=" + id + " ne postoji");
        }
    }

    /** Kršenje poslovnog pravila → 409. */
    public static class BusinessRuleException extends RuntimeException {
        public BusinessRuleException(String message) {
            super(message);
        }
    }

    /** Klijent je poslao If-Match sa zastarelom verzijom → 412. */
    public static class PreconditionFailedException extends RuntimeException {
        public PreconditionFailedException(String message) {
            super(message);
        }
    }
}
