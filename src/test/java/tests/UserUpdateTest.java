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

import static org.apache.http.HttpStatus.*;
import static org.junit.Assert.*;

public class UserUpdateTest extends BaseTest {
    private static final Faker FAKER = new Faker(new Locale("en"));

    private final UserRequest user = new UserRequest(FAKER.internet().emailAddress(), FAKER.internet().password(), FAKER.name().username());
    private String accessToken;
    private static final String EXPECTED_TEXT = "You should be authorised";

    @Before
    public void setUpUser(){
        Response response = UserClient.createUser(user);
        this.accessToken = response.as(UserResponse.class).getAccessToken();
    }

    @After
    public void tearDown(){
        if (accessToken != null) {
            Response response = UserClient.deleteUser(accessToken);
            assertDelete(response);
        }
    }

    @Test
    @Description("Обновление данных авторизованного пользователя")
    public void updateAuthUser(){
        updateVariables();
        Response response = UserClient.updateUser(user, accessToken);
        assertSuccessUpdate(response);
    }

    @Test
    @Description("Обновление пароля авторизованного пользователя")
    public void updateAuthUserPassword(){
        updatePassword();
        Response response = UserClient.updateUser(user, accessToken);
        assertSuccessUpdate(response);
        accessToken = (UserClient.loginUser(user)).as(UserResponse.class).getAccessToken();
    }

    @Test
    @Description("Обновление данных Неавторизованного пользователя")
    public void updateWithoutAuthUser(){
        updateVariables();
        Response response = UserClient.updateUserWithoutAuth(user);
        assertErrorUpdate(response);
    }

    @Step("Проверить успешное удаление юзера")
    private void assertDelete(Response response) {
        response.then().statusCode(SC_ACCEPTED);
        UserResponse userResponse = response.as(UserResponse.class);
        assertTrue(userResponse.getSuccess());
        assertEquals("User successfully removed", userResponse.getMessage());
    }

    @Step("Обновление значение email и name у пользователя")
    private void updateVariables(){
        user.setEmail(FAKER.internet().emailAddress());
        user.setName(FAKER.name().username());
    }

    @Step("Обновление пароля")
    private void updatePassword(){
        user.setPassword(FAKER.internet().password());
    }

    @Step("Проверить успешное изменение данных авторизованного пользователя")
    private void assertSuccessUpdate(Response response){
        response.then().statusCode(SC_OK);

        UserResponse userResponse = response.as(UserResponse.class);

        assertTrue(userResponse.getSuccess());
        assertEquals(user.getEmail(), userResponse.getUser().getEmail());
        assertEquals(user.getName(), userResponse.getUser().getName());
    }

    @Step("Проверить ошибку при изменение данных Неавторизованного пользователя")
    private void assertErrorUpdate(Response response){
        response.then().statusCode(SC_UNAUTHORIZED);

        UserResponse userResponse = response.as(UserResponse.class);

        assertFalse(userResponse.getSuccess());
        assertEquals(EXPECTED_TEXT, userResponse.getMessage());
    }
}
