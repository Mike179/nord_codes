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

@Feature("Действия пользователя")
public class ActionTests extends WireMockConfig {

    private final ApiClient client = new ApiClient();

    @Test
    @DisplayName("Успешный ACTION после LOGIN")
    @Story("Пользователь выполняет действие")
    @Severity(SeverityLevel.CRITICAL)
    void action_success_test() {
        String token = TokenGenerator.validToken();

        step("Настраиваем mock для успешного LOGIN", () -> {
            wireMockServer.stubFor(post(urlEqualTo("/auth"))
                    .willReturn(aResponse().withStatus(200)));
        });

        step("Настраиваем mock для успешного ACTION", () -> {
            wireMockServer.stubFor(post(urlEqualTo("/doAction"))
                    .willReturn(aResponse().withStatus(200)));
        });

        step("Пользователь выполняет LOGIN", () -> {
            client.login(token);
        });

        step("Пользователь выполняет ACTION", () -> {
            client.action(token)
                    .then()
                    .statusCode(200)
                    .body("result", equalTo("OK"));
        });

        step("Проверяем вызов внешнего сервиса /doAction", () -> {
            wireMockServer.verify(postRequestedFor(urlEqualTo("/doAction"))
                    .withRequestBody(containing("token=" + token)));
        });
    }

    @Test
    @DisplayName("Ошибка ACTION без предварительного LOGIN")
    @Story("Пользователь выполняет действие")
    @Severity(SeverityLevel.CRITICAL)
    void action_without_login_test() {
        String token = TokenGenerator.validToken();

        step("Пользователь пытается выполнить ACTION без LOGIN", () -> {
            client.action(token)
                    .then()
                    .statusCode(403)
                    .body("result", equalTo("ERROR"))
                    .body("message", notNullValue());
        });

        step("Проверяем, что внешний сервис не был вызван", () -> {
            wireMockServer.verify(0, postRequestedFor(urlEqualTo("/doAction")));
        });
    }

    @Test
    @DisplayName("Ошибка ACTION с невалидным токеном")
    @Story("Пользователь выполняет действие")
    @Severity(SeverityLevel.NORMAL)
    void action_invalid_token_test() {

        step("Пользователь отправляет ACTION с невалидным токеном", () -> {
            client.action(TokenGenerator.invalidToken())
                    .then()
                    .statusCode(400)
                    .body("result", equalTo("ERROR"))
                    .body("message", notNullValue());
        });

        step("Проверяем, что внешний сервис не был вызван", () -> {
            wireMockServer.verify(0, postRequestedFor(urlEqualTo("/doAction")));
        });
    }

    @Test
    @DisplayName("Ошибка ACTION при падении внешнего сервиса")
    @Story("Пользователь выполняет действие")
    @Severity(SeverityLevel.CRITICAL)
    void action_external_error_test() {
        String token = TokenGenerator.validToken();

        step("Настраиваем mock для успешного LOGIN", () -> {
            wireMockServer.stubFor(post(urlEqualTo("/auth"))
                    .willReturn(aResponse().withStatus(200)));
        });

        step("Настраиваем mock с ошибкой для ACTION", () -> {
            wireMockServer.stubFor(post(urlEqualTo("/doAction"))
                    .willReturn(aResponse().withStatus(500)));
        });

        step("Пользователь выполняет LOGIN", () -> {
            client.login(token);
        });

        step("Пользователь выполняет ACTION и получает ошибку", () -> {
            client.action(token)
                    .then()
                    .statusCode(500)
                    .body("result", equalTo("ERROR"))
                    .body("message", notNullValue());
        });

        step("Проверяем, что внешний сервис был вызван", () -> {
            wireMockServer.verify(postRequestedFor(urlEqualTo("/doAction")));
        });
    }
}