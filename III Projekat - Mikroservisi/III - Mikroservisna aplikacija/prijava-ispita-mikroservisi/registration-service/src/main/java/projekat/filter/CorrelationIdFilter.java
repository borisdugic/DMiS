package projekat.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(CorrelationIdFilter.class);

    private static final String ZAGLAVLJE = "X-Correlation-Id";

    // Preuzimanje i evidentiranje identifikatora zahteva.
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String correlationId = request.getHeader(ZAGLAVLJE);

        // Generisanje identifikatora ako nije prosledjen.
        if (correlationId == null
                || !correlationId.matches("[a-zA-Z0-9._-]{1,80}")) {
            correlationId = UUID.randomUUID().toString();
        }

        // Cuvanje identifikatora tokom obrade zahteva.
        MDC.put("correlationId", correlationId);

        try {
            log.info("[358] [{}] {} {}",
                    correlationId,
                    request.getMethod(),
                    request.getRequestURI());

            filterChain.doFilter(request, response);

        } finally {
            // Uklanjanje identifikatora nakon obrade zahteva.
            MDC.remove("correlationId");
        }
    }
}
