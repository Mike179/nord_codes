package tests;

import client.ApiClient;
import config.WireMockConfig;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utils.TokenGenerator;

import static io.qameta.allure.Allure.step;
import static org.hamcrest.Matchers.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Авторизация")
public class LoginTests extends WireMockConfig {

    private final ApiClient client = new ApiClient();

    @Test
    @DisplayName("Успешный LOGIN с валидным токеном")
    @Story("Пользователь логинится")
    @Severity(SeverityLevel.CRITICAL)
    void login_success_test() {
        String token = TokenGenerator.validToken();

        step("Настраиваем mock для успешной авторизации", () -> {
            wireMockServer.stubFor(post(urlEqualTo("/auth"))
                    .willReturn(aResponse().withStatus(200)));
        });

        step("Пользователь отправляет LOGIN запрос", () -> {
            client.login(token)
                    .then()
                    .statusCode(200)
                    .body("result", equalTo("OK"));
        });

        step("Проверяем, что внешний сервис получил корректный token", () -> {
            wireMockServer.verify(postRequestedFor(urlEqualTo("/auth"))
                    .withRequestBody(containing("token=" + token)));
        });
    }

    @Test
    @DisplayName("Ошибка LOGIN при падении внешнего сервиса")
    @Story("Пользователь логинится")
    @Severity(SeverityLevel.CRITICAL)
    void login_external_error_test() {
        String token = TokenGenerator.validToken();

        step("Настраиваем mock с ошибкой внешнего сервиса", () -> {
            wireMockServer.stubFor(post(urlEqualTo("/auth"))
                    .willReturn(aResponse().withStatus(500)));
        });

        step("Пользователь отправляет LOGIN запрос и получает ошибку", () -> {
            client.login(token)
                    .then()
                    .statusCode(500)
                    .body("result", equalTo("ERROR"))
                    .body("message", notNullValue());
        });

        step("Проверяем, что внешний сервис был вызван", () -> {
            wireMockServer.verify(postRequestedFor(urlEqualTo("/auth")));
        });
    }

    @Test
    @DisplayName("Ошибка LOGIN при невалидном токене")
    @Story("Пользователь логинится")
    @Severity(SeverityLevel.NORMAL)
    void login_invalid_token_test() {
        String token = TokenGenerator.invalidToken();

        step("Пользователь отправляет LOGIN с невалидным токеном", () -> {
            client.login(token)
                    .then()
                    .statusCode(400)
                    .body("result", equalTo("ERROR"))
                    .body("message", notNullValue());
        });
    }
}