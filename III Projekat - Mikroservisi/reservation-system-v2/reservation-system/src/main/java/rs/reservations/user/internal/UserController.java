package rs.reservations.user.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.reservations.user.UserApi;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Korisnici")
public class UserController {

    private final UserApi userApi;

    public UserController(UserApi userApi) {
        this.userApi = userApi;
    }

    @GetMapping("/me")
    @Operation(summary = "Ko sam ja? (provera prijave i uloge)")
    public UserApi.UserSummary me() {
        return userApi.currentUser();
    }
}
