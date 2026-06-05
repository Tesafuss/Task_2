package clients;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.UserRequest;
import models.UserResponse;

import static constants.ApiConfig.*;
import static io.restassured.RestAssured.given;

public class UserClient {

    @Step("регистрация юзера")
    public static Response createUser(UserRequest user) {
        Response response = given()
                .body(user)
                .post(REGISTER);
        return response;
    }

    @Step("Удаление юзера")
    public static Response deleteUser(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .delete(USER);
    }

    @Step("Логин юзера")
    public static Response loginUser(UserRequest user){
        Response response =given()
                .body(user)
                .post(LOGIN);
        return response;
    }
}

