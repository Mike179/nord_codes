package client;

import config.TestConfig;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ApiClient {

    @Step("Отправка запроса: action={action}, token={token}")
    public Response sendRequest(String action, String token) {
        return given()
                .baseUri(TestConfig.BASE_URL)
                .header("X-Api-Key", TestConfig.API_KEY)
                .contentType(ContentType.URLENC)
                .accept(ContentType.JSON)
                .formParam("action", action)
                .formParam("token", token)
                .log().all()
                .when()
                .post("/endpoint")
                .then()
                .log().all()
                .extract()
                .response();
    }

    @Step("LOGIN с токеном {token}")
    public Response login(String token) {
        return sendRequest("LOGIN", token);
    }

    @Step("ACTION с токеном {token}")
    public Response action(String token) {
        return sendRequest("ACTION", token);
    }

    @Step("LOGOUT с токеном {token}")
    public Response logout(String token) {
        return sendRequest("LOGOUT", token);
    }

    @Step("Запрос с кастомным API key: {apiKey}")
    public Response sendWithApiKey(String action, String token, String apiKey) {
        return given()
                .baseUri(TestConfig.BASE_URL)
                .header("X-Api-Key", apiKey)
                .contentType(ContentType.URLENC)
                .accept(ContentType.JSON)
                .formParam("action", action)
                .formParam("token", token)
                .when()
                .post("/endpoint")
                .then()
                .extract()
                .response();
    }
}