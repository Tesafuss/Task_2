package tests;

import clients.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.UserRequest;
import models.UserResponse;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Test;

import java.util.Locale;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class UserCreateTest extends BaseTest {

    private static final Faker FAKER = new Faker(new Locale("en"));

    private final UserRequest user = new UserRequest(FAKER.internet().emailAddress(), FAKER.internet().password(), FAKER.name().username());
    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            Response response = UserClient.deleteUser(accessToken);
            assertDelete(response);
        }
    }

    @Test
    @Description("Проверка создания уникального юзера с полным набором данных для регистрации")
    public void createUniqueUser() {
        Response response = UserClient.createUser(user);

        this.accessToken = response.as(UserResponse.class).getAccessToken();

        assertCreated(response);
    }

    @Test
    @Description("Проверить создание дубля уже существующего юзера")
    public void createDuplicateUser() {
        Response response = UserClient.createUser(user);

        UserResponse userResponse = response.as(UserResponse.class);
        this.accessToken = userResponse.getAccessToken();

        assertCreated(response);

        //Попытались повторно создать юзера и переписали response
        response = UserClient.createUser(user);

        //Проверка, что появляется ошибка при создании дубля
        assertDuplicateError(response);
    }

    @Step("Проверить успешное удаление юзера")
    private void assertDelete(Response response) {
        response.then().statusCode(SC_ACCEPTED);
        UserResponse userResponse = response.as(UserResponse.class);
        assertTrue(userResponse.getSuccess());
        assertEquals("User successfully removed", userResponse.getMessage());
    }

    @Step("Проверить успешную регистрацию юзера: статус 200, в ответе есть accessToken и refreshToken")
    private void assertCreated(Response response) {
        response.then().statusCode(SC_OK);
        response.then().assertThat().body("accessToken", notNullValue());
        response.then().assertThat().body("refreshToken", notNullValue());
    }

    @Step("Проверить ошибку при создании дубля юзера")
    private void assertDuplicateError(Response response) {
        response.then().statusCode(SC_FORBIDDEN);

        assertEquals("User already exists", response.as(UserResponse.class).getMessage());
    }
}