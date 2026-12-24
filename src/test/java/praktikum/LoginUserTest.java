package praktikum;

import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class LoginUserTest {

    private String email;
    private String accessToken;

    @Before
    public void setUp() {
        email = ApiClient.uniqueEmail();
        Response registration = ApiClient.register(email, "password123", "Муся");
        accessToken = registration.path("accessToken");
    }

    @After
    public void tearDown() {
        ApiClient.deleteUser(accessToken);
    }

    @Test
    public void loginWithExistingUserSucceeds() {
        Response response = ApiClient.login(email, "password123");

        assertEquals(200, response.statusCode());
        assertEquals(Boolean.TRUE, response.path("success"));
        assertEquals(email, response.path("user.email"));
    }

    @Test
    public void loginWithWrongPasswordFails() {
        Response response = ApiClient.login(email, "wrongPassword");

        assertEquals(401, response.statusCode());
        assertEquals(Boolean.FALSE, response.path("success"));
        assertEquals("email or password are incorrect", response.path("message"));
    }

    @Test
    public void loginWithWrongEmailFails() {
        Response response = ApiClient.login("nosuch" + email, "password123");

        assertEquals(401, response.statusCode());
        assertEquals(Boolean.FALSE, response.path("success"));
        assertEquals("email or password are incorrect", response.path("message"));
    }
}

