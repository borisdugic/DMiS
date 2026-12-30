package rs.reservations.common;

/** Prekršeno poslovno pravilo → 409. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
