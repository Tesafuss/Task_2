package tests;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import org.junit.BeforeClass;

public class BaseTest {

    @BeforeClass
    public static void setUp() {
        // Устанавливаем один раз для всех запросов
        RestAssured.baseURI = "https://qa-stellarburgers.education-services.ru";
        RestAssured.requestSpecification = new RequestSpecBuilder()
                .addHeader("Content-type", "application/json")
                .build();
    }
}
