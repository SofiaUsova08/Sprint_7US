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
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.greaterThan;

public class CourierLoginTests extends CourierCreatingTests{
    //Создаем объект курьер для дальнейшей передачи в методы
    Courier courier = new Courier("Catkis", "Catkis", "Catkis");

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
    }

    @Test
    @Description("Тест для проверки успешного Логина курьера в системе")
    public void checkSuccessfulLogin() {
        //сначало создаем курьера в системе используя метод для шага "Создание курьера" и родительского класса CourierCreatingTests
        createNewCourier(courier);
        Response response = courierLogin(courier);
        response.then().assertThat().body("id", notNullValue())
                .and()
                .body("id", greaterThan(0))
                .and()
                .statusCode(200);
    }


    @Test
    @Description("Проверяем что без пароля нельзя залогиниться")
    public void checkCannotLoginWithoutPassword() {
        createNewCourier(courier);
        String lg = courier.getLogin();
        String ps  = "";
        Response response = courierLogin(lg, ps);
        response.then().assertThat().body("message",equalTo("Недостаточно данных для входа"))
                .and()
                .statusCode(400);
    }

    @Test
    @Description("Проверяем что без логина нельзя залогиниться")
    public void checkCannotLoginWithoutLogin() {
        createNewCourier(courier);
        String lg = "";
        String ps  = courier.getPassword();
        Response response = courierLogin(lg, ps);
        response.then().assertThat().body("message",equalTo("Недостаточно данных для входа"))
                .and()
                .statusCode(400);
    }


    @Test
    @Description("Проверяем что с неверным паролем нельзя залогиниться")
    public void checkCannotLoginWithWrongPassword() {
        createNewCourier(courier);
        String lg = courier.getLogin();
        String ps  = "Jjsdhsdgfheg";
        Response response = courierLogin(lg, ps);
        response.then().assertThat().body("message",equalTo("Учетная запись не найдена"))
                .and()
                .statusCode(404);
    }

    @Test
    @Description("Проверяем что с неверным логином нельзя залогиниться")
    public void checkCannotLoginWithWrongLogin() {
        createNewCourier(courier);
        String lg = "fjsdfhjd";
        String ps  = courier.getPassword();
        Response response = courierLogin(lg, ps);
        response.then().assertThat().body("message",equalTo("Учетная запись не найдена"))
                .and()
                .statusCode(404);
    }

    @Test
    @Description("Проверяем, что авторизация под несуществующим пользователем, возвращает ошибку")
    public void checkCannotLoginWithWrongLoginAndPassword() {
        String lg = "fjsdfhjd";
        String ps  = "fjsdfhjkjhd";
        Response response = courierLogin(lg, ps);
        response.then().assertThat().body("message",equalTo("Учетная запись не найдена"))
                .and()
                .statusCode(404);
    }


    // метод для шага "Логин курьера в системе" (немного отличаестя от метода в классе CourierCreatingTests)
    @Step("Send POST request to /api/v1/courier/login")
    public Response courierLogin(String login, String password) {
        // Создаём Map для хранения логина и пароля и добавляем их в мапу а мапу в body
        Map<String, String> authorizationData = new HashMap<>();
        authorizationData.put("login", login);
        authorizationData.put("password", password);
        Response response = given()
                .header("Content-type", "application/json")
                .body(authorizationData)
                .post("/api/v1/courier/login");
        return response;
    }

    // Удаляем созданного курьера после каждого теста
    @AfterEach
    public void deleteCourierAfterEach() {
        deleteCourier(courier);
    }

}

