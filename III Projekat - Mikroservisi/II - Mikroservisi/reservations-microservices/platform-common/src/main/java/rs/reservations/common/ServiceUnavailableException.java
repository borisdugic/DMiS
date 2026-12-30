package rs.reservations.common;

/** Drugi servis nije dostupan → 503. */
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String message) {
        super(message);
    }
}
