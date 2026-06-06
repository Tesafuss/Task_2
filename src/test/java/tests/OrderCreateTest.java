package tests;

import clients.IngredientsClient;
import clients.OrderClient;
import clients.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import models.UserRequest;
import models.UserResponse;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.equalTo;

import java.util.List;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class OrderCreateTest extends BaseTest {

    private static final Faker FAKER = new Faker(new Locale("en"));

    private final UserRequest user = new UserRequest(FAKER.internet().emailAddress(), FAKER.internet().password(), FAKER.name().username());
    private String accessToken;
    private List<String> ingredients;
    private static final String MESSAGEWITHOUTINGREDIENTS = "Ingredient ids must be provided";

    @Before
    public void setUpUser() {
        Response response = UserClient.createUser(user);
        this.accessToken = response.as(UserResponse.class).getAccessToken();
        ingredients = IngredientsClient.getIngredientHash(2);
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            Response response = UserClient.deleteUser(accessToken);
            assertDelete(response);
        }
    }

    @Test
    @Description("Создание заказа с авторизацией")
    public void createOrderWithAuth() {
        Response response = OrderClient.createOrderAuthUser(accessToken, ingredients);
        checkSuccessCreateOrder(response);
    }

    @Test
    @Description("Создание заказа без авторизации")
    public void createOrderWithoutAuth(){
        Response response = OrderClient.createOrderWithouthAuthUser(ingredients);
        checkSuccessCreateOrderWithoutAuth(response);
    }

    @Test
    @Description("Создание заказа без ингрединтов")
    public void createOrderWithAuthWithoutIngredients(){
        Response response = OrderClient.createOrderAuthUser(accessToken, List.of());
        checkErrorCreateOrderWithoutIngridents(response);
    }

    @Test
    @Description("Создание заказа с некорректным хешем ингредиентов")
    public void createOrderWithAuthWithWrongIngredientsHash(){
        Response response = OrderClient.createOrderAuthUser(accessToken, List.of("incorrect_hash1", "incorrect_hash2"));
        checkErrorCreateOrderWithWrongIngridents(response);
    }

    @Step("Проверить успех при создании заказа авторизованным пользователем с корректными хешами ингредиентов")
    private void checkSuccessCreateOrder(Response response) {
        response.then().statusCode(SC_OK);

        response.then().assertThat().body("success", equalTo(true));
        response.then().assertThat().body("order.number", notNullValue());
        response.then().assertThat().body("order.owner.email", equalTo(user.getEmail()));
    }

    @Step("Проверить успех при создании заказа неавторизованным пользователем")
    private void checkSuccessCreateOrderWithoutAuth(Response response){
        response.then().statusCode(SC_OK);
        response.then().assertThat().body("success", equalTo(true));
        response.then().assertThat().body("order.number", notNullValue());
    }

    @Step("Проверить ошибку при создании заказа авторизованным пользователем без ингредиентов")
    private void checkErrorCreateOrderWithoutIngridents(Response response){
        response.then().statusCode(SC_BAD_REQUEST);
        response.then().assertThat().body("success", equalTo(false));
        response.then().assertThat().body("message", equalTo(MESSAGEWITHOUTINGREDIENTS));
    }

    @Step("Проверить ошибку при создании заказа авторизованным пользователем с некорректным хешем ингредиентов")
    private void checkErrorCreateOrderWithWrongIngridents(Response response){
        response.then().statusCode(SC_INTERNAL_SERVER_ERROR);
    }

    @Step("Проверить успешное удаление юзера")
    private void assertDelete(Response response) {
        response.then().statusCode(SC_ACCEPTED);
        UserResponse userResponse = response.as(UserResponse.class);
        assertTrue(userResponse.getSuccess());
        assertEquals("User successfully removed", userResponse.getMessage());
    }
}
