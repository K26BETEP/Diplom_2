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
        ApiClient.register(email, "password123", "Муся");
        accessToken = ApiClient.register(email, "password123", "Муся").path("accessToken");

        Response duplicate = ApiClient.register(email, "password123", "Муся");

        assertEquals(403, duplicate.statusCode());
        assertEquals(Boolean.FALSE, duplicate.path("success"));
        assertEquals("User already exists", duplicate.path("message"));
    }
}