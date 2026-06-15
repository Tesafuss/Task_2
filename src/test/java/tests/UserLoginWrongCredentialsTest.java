package tests;

import clients.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.UserRequest;
import models.UserResponse;
import net.datafaker.Faker;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Locale;

import static org.apache.http.HttpStatus.SC_ACCEPTED;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(Parameterized.class)
public class UserLoginWrongCredentialsTest extends BaseTest {

    private static final Faker FAKER = new Faker(new Locale("en"));

    private static final String EMAIL = FAKER.internet().emailAddress();
    private static final String PASSWORD = FAKER.internet().password();

    private static final String EXPECTED_TEXT = "email or password are incorrect";

    private final UserRequest user;

    private static String accessToken;

    public UserLoginWrongCredentialsTest(UserRequest user) {
        this.user = user;
    }

    @Parameterized.Parameters(name = "{index}: User {0}")
    public static Object[][] userCreateData() {
        return new Object[][]{
                {new UserRequest(EMAIL, FAKER.internet().password(), null)},
                {new UserRequest(FAKER.internet().emailAddress(), PASSWORD, null)}
        };
    }

    @BeforeClass
    public static void setUpUser() {
        Response response = UserClient.createUser(
                new UserRequest(EMAIL, PASSWORD, FAKER.name().username())
        );
        accessToken = response.as(UserResponse.class).getAccessToken();
    }

    @AfterClass
    public static void tearDown() {
        if (accessToken != null) {
            Response response = UserClient.deleteUser(accessToken);
            assertDelete(response);
        }
    }

    @Test
    @Description("Логин с неверным email,  логин с неверным password")
    public void loginWithWrongCredentials() {
        Response response = UserClient.loginUser(user);
        assertErrorWithWrongCredentials(response);
    }

    @Step("Проверить ошибку при логине с неверным password или email")
    public void assertErrorWithWrongCredentials(Response response) {
        response.then().statusCode(SC_UNAUTHORIZED);

        assertEquals(EXPECTED_TEXT, response.as(UserResponse.class).getMessage());
    }

    @Step("Проверить успешное удаление юзера")
    private static void assertDelete(Response response) {
        response.then().statusCode(SC_ACCEPTED);
        UserResponse userResponse = response.as(UserResponse.class);
        assertTrue(userResponse.getSuccess());
        assertEquals("User successfully removed", userResponse.getMessage());
    }
}
