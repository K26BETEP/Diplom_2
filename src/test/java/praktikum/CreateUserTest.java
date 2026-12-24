package praktikum;

import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CreateUserTest {

    private String accessToken;

    @After
    public void tearDown() {
        ApiClient.deleteUser(accessToken);
    }

    @Test
    public void uniqueUserCanBeCreated() {
        String email = ApiClient.uniqueEmail();
        Response response = ApiClient.register(email, "password123", "Муся");

        assertEquals(200, response.statusCode());
        assertEquals(Boolean.TRUE, response.path("success"));
        assertEquals(email, response.path("user.email"));

        accessToken = response.path("accessToken");
    }

    @Test
    public void duplicateUserCannotBeCreated() {
        String email = ApiClient.uniqueEmail();
        ApiClient.register(email, "password123", "Муся"); // первый — заходим
        accessToken = ApiClient.register(email, "password123", "Муся").path("accessToken");

        Response duplicate = ApiClient.register(email, "password123", "Муся");

        assertEquals(403, duplicate.statusCode());
        assertEquals(Boolean.FALSE, duplicate.path("success"));
        assertEquals("User already exists", duplicate.path("message"));
    }

    @Test
    public void userWithoutRequiredFieldCannotBeCreated() {
        String email = ApiClient.uniqueEmail();

        String[][] variants = {
                {null, "password123", "Муся"},   // нет email
                {email, null, "Муся"},           // нет пароля
                {email, "password123", null}     // нет имени
        };

        for (String[] v : variants) {
            Response response = ApiClient.register(v[0], v[1], v[2]);
            assertEquals(403, response.statusCode());
            assertEquals(Boolean.FALSE, response.path("success"));
            assertEquals("Email, password and name are required fields", response.path("message"));
        }
    }
}
