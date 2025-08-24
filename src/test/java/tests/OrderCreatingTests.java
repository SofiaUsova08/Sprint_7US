package tests;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import jdk.jfr.Description;
import models.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.Arrays;
import java.util.List;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.greaterThan;

public class OrderCreatingTests {


    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
    }


    @ParameterizedTest
    @Description("Базовый тест для проверки создания нового заказа")
    @CsvSource({
            "Малютка, Охотница, ул. Котиков 3, 4, 89009877890, 5, 2025-09-06, Без комментариев, 'BLACK'",
            "Малютка, Охотница, ул. Котиков 3, 4, 89009877890, 5, 2025-09-06, Без комментариев, 'GREY'",
            "Малютка, Охотница, ул. Котиков 3, 4, 89009877890, 5, 2025-09-06, Без комментариев, 'BLACK,GREY'",
            "Малютка, Охотница, ул. Котиков 3, 4, 89009877890, 5, 2025-09-06, Без комментариев, ''"
    })
    public void checkSuccessfulOrder(String firstName, String lastName, String address, String metroStation, String phone, int rentTime, String deliveryDate, String comment, String color) {
        Response response = createNewOrder(firstName, lastName, address, metroStation, phone, rentTime, deliveryDate, comment, color);
        response.then().assertThat().body("track", notNullValue())
                .and()
                .body("track", greaterThan(0))
                .and()
                .statusCode(201);
        int track = response.then().extract().path("track");
        System.out.println(track);
    }


    // метод для шага "Создание заказа"
    @Step("Send POST request to /api/v1/orders")
    public Response createNewOrder(String firstName, String lastName, String address, String metroStation, String phone, int rentTime, String deliveryDate, String comment, String color) {
        List<String> colorList = Arrays.asList(color.split(","));
        Order order = new Order(
                firstName, lastName, address, metroStation, phone,
                rentTime, deliveryDate, comment, colorList
        );
        Response response = given()
                .header("Content-type", "application/json")
                .body(order)
                .post("/api/v1/orders");
        return response;
    }

}
