package clients;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;

import static constants.ApiConfig.INGREDIENTS;
import static io.restassured.RestAssured.given;


public class IngredientsClient {
    @Step("Получение списка продуктов")
    public static Response getIngredients() {
        Response response = given()
                .get(INGREDIENTS);
        return response;
    }

    @Step("Получить хеш для определенного количества товаров")
    public static List<String> getIngredientHash(int count) {
        Response response = getIngredients();
        List<String> hash = response.jsonPath().getList("data._id", String.class);
        if (hash.size() >= count) {
            return new ArrayList<>(hash.subList(0, count));
        } else {
            throw new RuntimeException("Список ингредиентов не содержит _id");
        }
    }
}
