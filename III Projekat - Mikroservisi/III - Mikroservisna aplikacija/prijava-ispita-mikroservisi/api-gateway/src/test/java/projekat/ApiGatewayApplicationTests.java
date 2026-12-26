package projekat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ApiGatewayApplicationTests {

    @Autowired
    private RouteLocator routeLocator;

    // Provera rutiranja zahteva prema student-service.
    @Test
    void testRutiranjaStudenata() {

        proveriRutu(
                "/api/studenti/1",
                "student-service",
                8081
        );
    }

    // Provera rutiranja zahteva prema registration-service.
    @Test
    void testRutiranjaPrijava() {

        proveriRutu(
                "/api/prijave/ispit/1",
                "registration-service",
                8082
        );
    }

    // Provera rutiranja zahteva prema exam-service.
    @Test
    void testRutiranjaIspita() {

        proveriRutu(
                "/api/ispiti/1",
                "exam-service",
                8083
        );
    }

    // Provera putanje, identifikatora rute i odredisnog porta.
    private void proveriRutu(
            String putanja, String nazivRute, int port) {

        MockServerHttpRequest zahtev =
                MockServerHttpRequest.get(putanja).build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(zahtev);

        Route ruta = routeLocator.getRoutes()
                .filterWhen(r -> Mono.from(
                        r.getPredicate().apply(exchange)
                ))
                .next()
                .block();

        assertNotNull(ruta);
        assertEquals(nazivRute, ruta.getId());
        assertEquals(port, ruta.getUri().getPort());
    }
}