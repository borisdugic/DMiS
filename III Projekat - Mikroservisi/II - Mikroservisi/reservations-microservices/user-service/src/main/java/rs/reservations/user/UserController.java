package rs.reservations.user;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.reservations.common.CurrentUser;
import rs.reservations.common.NotFoundException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Transactional(readOnly = true)
public class UserController {

    private final AppUserRepository repository;

    public UserController(AppUserRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/me")
    @Operation(summary = "Podaci o prijavljenom korisniku")
    public UserDtos.UserResponse me() {
        Long id = CurrentUser.get().id();
        return repository.findById(id).map(UserDtos.UserResponse::from)
                .orElseThrow(() -> new NotFoundException("Korisnik", id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Svi korisnici (ADMIN)")
    public List<UserDtos.UserResponse> all() {
        return repository.findAllByOrderByUsernameAsc().stream().map(UserDtos.UserResponse::from).toList();
    }
}
