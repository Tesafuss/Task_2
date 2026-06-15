package tests;

import clients.IngredientsClient;
import clients.OrderClient;
import clients.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.UserRequest;
import models.UserResponse;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Locale;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class OrderListTest extends BaseTest {
    private static final Faker FAKER = new Faker(new Locale("en"));

    private final UserRequest user = new UserRequest(FAKER.internet().emailAddress(), FAKER.internet().password(), FAKER.name().username());
    private String accessToken;
    private List<String> ingredients;
    private static final String MESSAGE = "You should be authorised";

    @Before
    public void setUpUser() {
        Response response = UserClient.createUser(user);
        this.accessToken = response.as(UserResponse.class).getAccessToken();
        ingredients = IngredientsClient.getIngredientHash(2);
        OrderClient.createOrderAuthUser(accessToken, ingredients);
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            Response response = UserClient.deleteUser(accessToken);
            assertDelete(response);
        }
    }

    @Test
    @Description("Запрос списка заказов авторизованным пользователем")
    public void getOrdersAuthUser() {
        Response response = OrderClient.getOrderListAuthUser(accessToken);
        checkOrderListAuthUser(response);
    }

    @Test
    @Description("Запрос на список заказов Неавторизованным пользователем")
    public void getOrdersWithoutAuthUser() {
        Response response = OrderClient.getOrderListWithoutAuthUser();
        checkOrderWithoutAuthUser(response);
    }

    @Step("Проверка что на запрос списка заказов авторизованным пользователем пришел не пустой список заказов")
    private void checkOrderListAuthUser(Response response) {
        response.then().statusCode(SC_OK);
        response.then().assertThat().body("orders.size()", greaterThan(0));
    }

    @Step("Проверка что на запрос списка заказов Неавторизованным пользователем пришла ошибка")
    private void checkOrderWithoutAuthUser(Response response) {
        response.then().statusCode(SC_UNAUTHORIZED);
        response.then().assertThat().body("message", equalTo(MESSAGE));
    }

    @Step("Проверить успешное удаление юзера")
    private void assertDelete(Response response) {
        response.then().statusCode(SC_ACCEPTED);
        UserResponse userResponse = response.as(UserResponse.class);
        assertTrue(userResponse.getSuccess());
        assertEquals("User successfully removed", userResponse.getMessage());
    }
}
