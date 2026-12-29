package praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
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
    @DisplayName("Успешный логин существующего пользователя")
    @Description("Пользователь может войти с корректными email и паролем; " +
            "в ответе приходят success = true и его email")
    public void loginWithExistingUserSucceeds() {
        Response response = ApiClient.login(email, "password123");

        assertEquals(HttpStatus.SC_OK, response.statusCode());
        assertEquals(Boolean.TRUE, response.path("success"));
        assertEquals(email, response.path("user.email"));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    @Description("Вход с некорректным паролем возвращает 401 Unauthorized " +
            "с сообщением \"email or password are incorrect\"")
    public void loginWithWrongPasswordFails() {
        Response response = ApiClient.login(email, "wrongPassword");

        assertEquals(HttpStatus.SC_UNAUTHORIZED, response.statusCode());
        assertEquals(Boolean.FALSE, response.path("success"));
        assertEquals("email or password are incorrect", response.path("message"));
    }

    @Test
    @DisplayName("Логин с несуществующим email")
    @Description("Вход с несуществующим email возвращает 401 Unauthorized " +
            "с сообщением \"email or password are incorrect\"")
    public void loginWithWrongEmailFails() {
        Response response = ApiClient.login("nosuch" + email, "password123");

        assertEquals(HttpStatus.SC_UNAUTHORIZED, response.statusCode());
        assertEquals(Boolean.FALSE, response.path("success"));
        assertEquals("email or password are incorrect", response.path("message"));
    }
}