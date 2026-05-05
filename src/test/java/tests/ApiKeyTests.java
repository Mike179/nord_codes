package tests;

import config.WireMockConfig;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utils.TokenGenerator;
import io.restassured.http.ContentType;

import static config.TestConfig.BASE_URL;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@Feature("API ключ")
public class ApiKeyTests extends WireMockConfig {

    @Test
    @DisplayName("Ошибка при отсутствии API ключа")
    @Story("Проверка авторизации")
    @Severity(SeverityLevel.CRITICAL)
    void no_api_key_test() {
        String token = TokenGenerator.validToken();

        step("Отправляем запрос без API ключа", () -> {
            given()
                    .baseUri(BASE_URL)
                    .contentType(ContentType.URLENC)
                    .formParam("action", "LOGIN")
                    .formParam("token", token)
                    .when()
                    .post("/endpoint")
                    .then()
                    .statusCode(401)
                    .body("result", equalTo("ERROR"));
        });
    }

    @Test
    @DisplayName("Ошибка при неверном API ключе")
    @Story("Проверка авторизации")
    @Severity(SeverityLevel.CRITICAL)
    void wrong_api_key_test() {
        String token = TokenGenerator.validToken();

        step("Отправляем запрос с неверным API ключом", () -> {
            given()
                    .baseUri(BASE_URL)
                    .header("X-Api-Key", "wrong")
                    .contentType(ContentType.URLENC)
                    .formParam("action", "LOGIN")
                    .formParam("token", token)
                    .when()
                    .post("/endpoint")
                    .then()
                    .statusCode(401)
                    .body("result", equalTo("ERROR"));
        });
    }
}