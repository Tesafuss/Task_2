package tests;

import clients.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.UserRequest;
import models.UserResponse;
import net.datafaker.Faker;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Locale;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(Parameterized.class)
public class UserCreateMissingFieldTest  extends BaseTest {

    private static final Faker FAKER = new Faker(new Locale("en"));

    private final UserRequest user;
    private static final String EXPECTEDTEXT = "Email, password and name are required fields";

    public UserCreateMissingFieldTest(UserRequest user){
        this.user = user;
    }

    @Parameterized.Parameters(name = "{index}: User {0}, message {1}")
    public static Object[][] userCreateData() {
        return new Object[][]{
                {new UserRequest(null, FAKER.internet().password(), FAKER.name().username())},
                {new UserRequest(FAKER.internet().emailAddress(), null, FAKER.name().username())},
                {new UserRequest(FAKER.internet().emailAddress(), FAKER.internet().password(), null)}
        };
    }

    @Step("Проверить ошибку при регистрации юзера без 1 из полей email, password or name")
    private void assertError(Response response, String EXPECTEDTEXT) {
        response.then().statusCode(SC_FORBIDDEN);

        UserResponse userResponse = response.as(UserResponse.class);
        assertEquals(EXPECTEDTEXT, userResponse.getMessage());
    }

    @Test
    @Description("Проверка создания юзера с отсутствием 1 из обязательных полей: email. password, name")
    public void CreateNewUserAndCheckResponse() {
        Response response = UserClient.createUser(user);

        assertError(response, EXPECTEDTEXT);
    }
}
