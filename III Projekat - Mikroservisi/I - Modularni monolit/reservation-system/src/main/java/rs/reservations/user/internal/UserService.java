package rs.reservations.user.internal;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.reservations.user.UserApi;

/**
 * Dve uloge u jednoj klasi:
 *  - UserDetailsService: Spring Security preko nje proverava korisničko ime i lozinku,
 *  - UserApi: ostali moduli preko nje saznaju ko je prijavljen.
 */
@Service
@Transactional(readOnly = true)
public class UserService implements UserApi, UserDetailsService {

    private final AppUserRepository repository;

    public UserService(AppUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        AppUser u = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Nepoznat korisnik: " + username));
        return User.withUsername(u.getUsername())
                .password(u.getPassword())
                .roles(u.getRole().name())          // postaje authority "ROLE_USER", "ROLE_ADMIN"...
                .disabled(!u.isEnabled())
                .build();
    }

    @Override
    public UserSummary currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Nema prijavljenog korisnika");
        }
        AppUser u = repository.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Prijavljeni korisnik ne postoji u bazi"));
        return new UserSummary(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getRole());
    }
}
