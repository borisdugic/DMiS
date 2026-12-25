package rs.reservations.user;

/**
 * Javni API modula "user". Drugi moduli vide samo ovaj interfejs i UserSummary/Role,
 * nikad entitet AppUser ni repozitorijum.
 */
public interface UserApi {

    /** Trenutno prijavljeni korisnik (iz Spring Security konteksta). */
    UserSummary currentUser();

    record UserSummary(Long id, String username, String fullName, String email, Role role) {
        public boolean hasRole(Role r) {
            return role == r;
        }
    }

    enum Role { USER, APPROVER, ADMIN }
}
