package projekat.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class CorrelationIdFilter implements GlobalFilter, Ordered {

    private static final Logger log =
            LoggerFactory.getLogger(CorrelationIdFilter.class);

    private static final String ZAGLAVLJE = "X-Correlation-Id";

    // Generisanje i prosledjivanje identifikatora zahteva.
    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             GatewayFilterChain chain) {

        String correlationId = UUID.randomUUID().toString();

        // Dodavanje identifikatora u zahtev.
        ServerWebExchange noviZahtev = exchange.mutate()
                .request(request -> request.headers(
                        headers -> headers.set(ZAGLAVLJE, correlationId)
                ))
                .build();

        // Dodavanje identifikatora u odgovor klijentu.
        exchange.getResponse().getHeaders()
                .set(ZAGLAVLJE, correlationId);

        // Evidentiranje zahteva u logu.
        log.info("[358] [{}] {} {}",
                correlationId,
                exchange.getRequest().getMethod(),
                exchange.getRequest().getURI().getPath());

        return chain.filter(noviZahtev);
    }

    // Odredjivanje prioriteta izvrsavanja filtera.
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}