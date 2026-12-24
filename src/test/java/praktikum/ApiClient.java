package praktikum;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class ApiClient {

    public static final String BASE_URL = "https://stellarburgers.education-services.ru";

    public static RequestSpecification spec() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .build();
    }

    // Поля со значением null не попадают в тело запроса — так тестируем «нет одного из полей»
    public static Map<String, String> user(String email, String password, String name) {
        Map<String, String> body = new HashMap<>();
        if (email != null) body.put("email", email);
        if (password != null) body.put("password", password);
        if (name != null) body.put("name", name);
        return body;
    }

    public static String uniqueEmail() {
        return "test" + System.currentTimeMillis() + "@yandex.ru";
    }

    public static Response register(String email, String password, String name) {
        return given().spec(spec()).body(user(email, password, name))
                .when().post("/api/auth/register");
    }

    public static Response login(String email, String password) {
        Map<String, String> body = new HashMap<>();
        if (email != null) body.put("email", email);
        if (password != null) body.put("password", password);
        return given().spec(spec()).body(body)
                .when().post("/api/auth/login");
    }

    public static void deleteUser(String accessToken) {
        if (accessToken == null) return;
        given().spec(spec())
                .header("Authorization", accessToken)
                .when().delete("/api/auth/user");
    }

    public static List<String> ingredientIds() {
        return given().spec(spec())
                .when().get("/api/ingredients")
                .jsonPath().getList("data._id");
    }

    public static Response createOrder(List<String> ingredients, String accessToken) {
        Map<String, List<String>> body = new HashMap<>();
        body.put("ingredients", ingredients);
        RequestSpecification request = given().spec(spec()).body(body);
        if (accessToken != null) {
            request.header("Authorization", accessToken);
        }
        return request.when().post("/api/orders");
    }
}
