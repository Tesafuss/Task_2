package tests;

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

import java.util.Locale;

import static org.apache.http.HttpStatus.SC_ACCEPTED;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class UserLoginTest extends BaseTest {

    private static final Faker FAKER = new Faker(new Locale("en"));

    private final UserRequest user = new UserRequest(FAKER.internet().emailAddress(), FAKER.internet().password(), FAKER.name().username());
    private String accessToken;

    @Before
    public void setUpUser() {
        Response response = UserClient.createUser(user);
        this.accessToken = response.as(UserResponse.class).getAccessToken();
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            Response response = UserClient.deleteUser(accessToken);
            assertDelete(response);
        }
    }

    @Test
    @Description("Проверка логина пользователя")
    public void loginUser() {
        Response response = UserClient.loginUser(user);

        assertSuccessLogin(response);
    }

    @Step("Проверка ответа при успешном логине пользователя: статус, success, accessToken, refreshToken")
    public void assertSuccessLogin(Response response) {
        response.then().statusCode(SC_OK);
        response.then().assertThat().body("accessToken", notNullValue());
        response.then().assertThat().body("refreshToken", notNullValue());

        UserResponse userResponse = response.as(UserResponse.class);
        assertTrue(userResponse.getSuccess());
    }

    @Step("Проверить успешное удаление юзера")
    private void assertDelete(Response response) {
        response.then().statusCode(SC_ACCEPTED);
        UserResponse userResponse = response.as(UserResponse.class);
        assertTrue(userResponse.getSuccess());
        assertEquals("User successfully removed", userResponse.getMessage());
    }
}
