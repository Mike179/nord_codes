package config;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;

import java.time.Duration;

import static org.awaitility.Awaitility.await;

public class WireMockConfig {

    protected static WireMockServer wireMockServer;

    @BeforeAll
    static void start() throws Exception {
        wireMockServer = new WireMockServer(8888);
        wireMockServer.start();

        AppRunner.start();

        await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(500))
                .until(() -> {
                    try {
                        RestAssured
                                .given()
                                .baseUri("http://localhost:8080")
                                .when()
                                .post("/endpoint")
                                .then()
                                .extract()
                                .statusCode();

                        return true;
                    } catch (Exception e) {
                        return false;
                    }
                });
    }

    @AfterEach
    void reset() {
        wireMockServer.resetAll();
    }

    @AfterAll
    static void stop() {
        wireMockServer.stop();
        AppRunner.stop();
    }
}