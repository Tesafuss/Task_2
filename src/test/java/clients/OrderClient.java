package clients;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.OrderRequest;

import java.util.List;

import static constants.ApiConfig.ORDERS;
import static io.restassured.RestAssured.given;

public class OrderClient {

    @Step("Создание заказа авторизованным пользователем")
    public static Response createOrderAuthUser(String accessToken, List<String> ingredients) {
        Response response = given()
                .header("Authorization", accessToken)
                .body(new OrderRequest(ingredients))
                .post(ORDERS);
        return response;
    }

    @Step("Создание заказа Неавторизованным пользователем")
    public static Response createOrderWithouthAuthUser(List<String> ingredients) {
        Response response = given()
                .body(new OrderRequest(ingredients))
                .post(ORDERS);
        return response;
    }

    @Step("Запрос списка заказов авторизованным пользователем")
    public static Response getOrderListAuthUser(String accessToken){
        Response response = given()
                .header("Authorization", accessToken)
                .get(ORDERS);
        return response;
    }

    @Step("Запрос списка заказов Неавторизованным пользователем")
    public static Response getOrderListWithoutAuthUser(){
        Response response = given()
                .get(ORDERS);
        return response;
    }
}
