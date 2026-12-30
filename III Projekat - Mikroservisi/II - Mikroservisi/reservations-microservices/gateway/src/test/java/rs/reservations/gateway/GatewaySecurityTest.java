package rs.reservations.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class GatewaySecurityTest {

    @Autowired
    WebTestClient client;

    @Test
    void requestWithoutToken_isRejectedAtTheGateway() {
        client.get().uri("/api/v1/resources")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void requestWithInvalidToken_isRejectedAtTheGateway() {
        client.get().uri("/api/v1/resources")
                .header("Authorization", "Bearer ovo.nije.token")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void healthIsPublic() {
        client.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }
}
