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
import static org.hamcrest.Matchers.notNullValue;

@Feature("Завершение сессии")
public class LogoutTests extends WireMockConfig {

    private final ApiClient client = new ApiClient();

    @Test
    @DisplayName("Успешный LOGOUT после LOGIN")
    @Story("Пользователь выходит из системы")
    @Severity(SeverityLevel.CRITICAL)
    void logout_success_test() {
        String token = TokenGenerator.validToken();

        step("Настраиваем mock для успешного LOGIN", () -> {
            wireMockServer.stubFor(post(urlEqualTo("/auth"))
                    .willReturn(aResponse().withStatus(200)));
        });

        step("Настраиваем mock для ACTION (понадобится для проверки)", () -> {
            wireMockServer.stubFor(post(urlEqualTo("/doAction"))
                    .willReturn(aResponse().withStatus(200)));
        });

        step("Пользователь выполняет LOGIN", () -> {
            client.login(token);
        });

        step("Пользователь выполняет LOGOUT", () -> {
            client.logout(token)
                    .then()
                    .statusCode(200)
                    .body("result", equalTo("OK"));
        });

        step("Проверяем, что токен удалён (ACTION больше недоступен)", () -> {
            client.action(token)
                    .then()
                    .statusCode(403)
                    .body("result", equalTo("ERROR"));
        });
    }

    @Test
    @DisplayName("Ошибка при повторном LOGOUT")
    @Story("Пользователь выходит из системы")
    @Severity(SeverityLevel.NORMAL)
    void logout_twice_test() {
        String token = TokenGenerator.validToken();

        step("Настраиваем mock для LOGIN", () -> {
            wireMockServer.stubFor(post(urlEqualTo("/auth"))
                    .willReturn(aResponse().withStatus(200)));
        });

        step("Пользователь выполняет LOGIN", () -> {
            client.login(token);
        });

        step("Пользователь выполняет первый LOGOUT", () -> {
            client.logout(token);
        });

        step("Пользователь повторно выполняет LOGOUT и получает ошибку", () -> {
            client.logout(token)
                    .then()
                    .statusCode(403)
                    .body("result", equalTo("ERROR"))
                    .body("message", notNullValue());
        });
    }

    @Test
    @DisplayName("Ошибка LOGOUT без предварительного LOGIN")
    @Story("Пользователь выходит из системы")
    @Severity(SeverityLevel.NORMAL)
    void logout_without_login_test() {
        String token = TokenGenerator.validToken();

        step("Пользователь пытается выполнить LOGOUT без LOGIN", () -> {
            client.logout(token)
                    .then()
                    .statusCode(403)
                    .body("result", equalTo("ERROR"))
                    .body("message", notNullValue());
        });
    }
}