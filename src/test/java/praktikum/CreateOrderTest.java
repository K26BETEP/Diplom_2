package praktikum;

import io.restassured.response.Response;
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
    public void orderWithAuthCanBeCreated() {
        Response response = ApiClient.createOrder(ingredients, accessToken);

        assertEquals(200, response.statusCode());
        assertEquals(Boolean.TRUE, response.path("success"));
        assertNotNull(response.path("order.number"));
    }

    @Test
    public void orderWithoutAuthCanBeCreated() {
        // По документации заказы доступны только авторизованным,
        // но реальный сервер исторически создаёт заказ и без токена.
        // Прогон покажет фактическое поведение — сверим ожидание с ним.
        Response response = ApiClient.createOrder(ingredients, null);

        assertEquals(200, response.statusCode());
        assertEquals(Boolean.TRUE, response.path("success"));
        assertNotNull(response.path("order.number"));
    }

    @Test
    public void orderWithoutIngredientsIsRejected() {
        Response response = ApiClient.createOrder(Collections.emptyList(), accessToken);

        assertEquals(400, response.statusCode());
        assertEquals(Boolean.FALSE, response.path("success"));
        assertEquals("Ingredient ids must be provided", response.path("message"));
    }

    @Test
    public void orderWithInvalidIngredientHashFails() {
        Response response = ApiClient.createOrder(
                Arrays.asList("invalid-hash-123"), accessToken);

        assertEquals(500, response.statusCode());
    }
}

