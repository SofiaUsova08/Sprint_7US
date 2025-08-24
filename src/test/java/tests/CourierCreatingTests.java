package tests;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import jdk.jfr.Description;
import models.Courier;
import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;


public class CourierCreatingTests {
    //Создаем объект курьер для дальнейшей передачи в методы
    Courier courier = new Courier("Catkis", "Catkis", "Catkis");


    @BeforeEach
    public void setUp() {
        // повторяющуюся для разных ручек часть URL запиcываем в переменную в BeforeEach
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
    }

    @Test
    @Description("Базовый тест для проверки создания нового курьера")
    public void checkNewCourierCreation() {
        Response response = createNewCourier(courier);
        response.then().assertThat().statusCode(201);
    }

    @Test
    @Description("Проверяем тело ответа при создании нового курьера ")
    public void checkResponseBodyNewCourierCreation() {
        Response response = createNewCourier(courier);
        response.then().assertThat().body("ok",equalTo(true));
    }


    @Test
    @Description("Проверяем не создание курьера без логина")
    public void checkCannotCreateCourierWithoutUsername() {
        //При создание обьекта логин пустая строка
        Courier courier1 = new Courier("", "dsdsdjd", "dkfjkds");
        Response response = createNewCourier(courier1);
        response.then().assertThat().body("message",equalTo("Недостаточно данных для создания учетной записи"))
                .and()
                .statusCode(400);
    }

    @Test
    @Description("Проверяем не создание курьера без пароля")
    public void checkCannotCreateCourierWithoutPassword() {
        //При создание обьекта пароль пустая строка
        Courier courier1 = new Courier("djfsjkhf", "", "dksdkjks");
        Response response = createNewCourier(courier1);
        response.then().assertThat().body("message",equalTo("Недостаточно данных для создания учетной записи"))
                .and()
                .statusCode(400);
    }


    @Test
    @Description("Тест для проверки не создания дубликата")
    public void checkCannotCreateDuplicateCourier() {
        Response response1 = createNewCourier(courier);
        Response response2 = createNewCourier(courier);
        response2.then().assertThat().body("message",equalTo("Этот логин уже используется"))
                .and()
                .statusCode(409);
    }



    // метод для шага "Создание курьера"
    @Step("Send POST request to /api/v1/courier")
    public Response createNewCourier(Courier courier){
        Response response = given()
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier");
        return response;
    }

    // метод для шага "Логин курьера в системе"
    @Step("Send POST request to /api/v1/courier/login")
    public Response courierLogin(Courier courier) {
        // Геттерами получаем логин и пароль курьера и сохраняем в переменные
        String login = courier.getLogin();
        String password = courier.getPassword();
        // Создаём Map для хранения логина и пароля и добавляем их в мапу а ее в body
        Map<String, String> authorizationData = new HashMap<>();
        authorizationData.put("login", login);
        authorizationData.put("password", password);
        Response response = given()
                .header("Content-type", "application/json")
                .body(authorizationData)
                .post("/api/v1/courier/login");
        return response;
    }

    // метод для шага "Удаление курьера в системе"
    @Step("Send DELETE request to /api/v1/courier/")
    public void deleteCourier(Courier courier) {
        //Сначала вызываем courierLogin чтобы получить id курьера, нужен для удаления
        Response loginResponse = courierLogin(courier);
        // Проверяем, успешен ли был логин, если да, удаляем курьера
        if (loginResponse.then().extract().statusCode() == 200) {
            int id = loginResponse.then().extract().path("id");
            given()
                    .header("Content-type", "application/json")
                    .delete("/api/v1/courier/" + id);
        }
        // Если логин не успешен, ничего не делаем
    }

    // Удаляем созданного курьера после каждого теста
    @AfterEach
    public void deleteCourierAfterEach() {
        deleteCourier(courier);
    }
}

