package rs.reservations.reservation.api;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/reservations/diagnostics")
public class DiagnosticsController {

    private final CircuitBreaker circuitBreaker;

    public DiagnosticsController(CircuitBreaker circuitBreaker) {
        this.circuitBreaker = circuitBreaker;
    }

    @GetMapping("/catalog-circuit-breaker")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> catalogCircuitBreaker() {

        CircuitBreaker.Metrics metrics = circuitBreaker.getMetrics();

        return Map.of(
                "name", circuitBreaker.getName(),
                "state", circuitBreaker.getState().name(),
                "failureRate", metrics.getFailureRate(),
                "successfulCalls", metrics.getNumberOfSuccessfulCalls(),
                "failedCalls", metrics.getNumberOfFailedCalls(),
                "notPermittedCalls", metrics.getNumberOfNotPermittedCalls()
        );
    }
}