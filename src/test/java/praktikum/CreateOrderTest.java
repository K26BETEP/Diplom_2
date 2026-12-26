package praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class CreateOrderTest {

    private String accessToken;
    private List<String> ingredients;

    @Before
    public void setUp() {
        accessToken = ApiClient.register(ApiClient.uniqueEmail(), "password123", "Муся")
                .path("accessToken");
        ingredients = ApiClient.ingredientIds();
    }

    @After
    public void tearDown() {
        ApiClient.deleteUser(accessToken);
    }

    @Test
    @DisplayName("Создание заказа авторизованным пользователем")
    @Description("Авторизованный пользователь может создать заказ из валидных ингредиентов; " +
            "в ответе приходят success = true и номер заказа")
    public void orderWithAuthCanBeCreated() {
        Response response = ApiClient.createOrder(ingredients, accessToken);

        assertEquals(HttpStatus.SC_OK, response.statusCode());
        assertEquals(Boolean.TRUE, response.path("success"));
        assertNotNull(response.path("order.number"));
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Неавторизованный пользователь также может создать заказ; " +
            "в ответе приходят success = true и номер заказа")
    public void orderWithoutAuthCanBeCreated() {
        Response response = ApiClient.createOrder(ingredients, null);

        assertEquals(HttpStatus.SC_OK, response.statusCode());
        assertEquals(Boolean.TRUE, response.path("success"));
        assertNotNull(response.path("order.number"));
    }

    @Test
    @DisplayName("Заказ без ингредиентов не создаётся")
    @Description("Запрос на создание заказа без списка ингредиентов возвращает 400 Bad Request " +
            "с сообщением \"Ingredient ids must be provided\"")
    public void orderWithoutIngredientsIsRejected() {
        Response response = ApiClient.createOrder(Collections.emptyList(), accessToken);

        assertEquals(HttpStatus.SC_BAD_REQUEST, response.statusCode());
        assertEquals(Boolean.FALSE, response.path("success"));
        assertEquals("Ingredient ids must be provided", response.path("message"));
    }

    @Test
    @DisplayName("Заказ с невалидным хешем ингредиента")
    @Description("Запрос на создание заказа с несуществующим хешем ингредиента возвращает 500 Internal Server Error")
    public void orderWithInvalidIngredientHashFails() {
        Response response = ApiClient.createOrder(
                Arrays.asList("invalid-hash-123"), accessToken);

        assertEquals(HttpStatus.SC_INTERNAL_SERVER_ERROR, response.statusCode());
    }
}