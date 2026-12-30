package rs.reservations.user;

import jakarta.validation.constraints.NotBlank;

public final class UserDtos {

    private UserDtos() {
    }

    public record LoginRequest(@NotBlank(message = "Korisničko ime je obavezno") String username,
                               @NotBlank(message = "Lozinka je obavezna") String password) {
    }

    /** Odgovor na prijavu: token koji klijent šalje u zaglavlju Authorization: Bearer ... */
    public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
    }

    public record UserResponse(Long id, String username, String fullName, String email, Role role) {
        static UserResponse from(AppUser u) {
            return new UserResponse(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getRole());
        }
    }
}
