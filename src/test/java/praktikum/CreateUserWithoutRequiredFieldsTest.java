package praktikum;

import io.restassured.response.Response;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import static org.junit.Assert.assertEquals;

@RunWith(Parameterized.class)
public class CreateUserWithoutRequiredFieldsTest {

    private final String email;
    private final String password;
    private final String name;

    public CreateUserWithoutRequiredFieldsTest(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }

    @Parameterized.Parameters(name = "Нет обязательного поля: {2}")
    public static Object[][] variants() {
        return new Object[][]{
                {null, "password123", "Муся"},
                {ApiClient.uniqueEmail(), null, "Муся"},
                {ApiClient.uniqueEmail(), "password123", null}
        };
    }

    @Test
    public void userWithoutRequiredFieldCannotBeCreated() {
        Response response = ApiClient.register(email, password, name);

        assertEquals(403, response.statusCode());
        assertEquals(Boolean.FALSE, response.path("success"));
        assertEquals("Email, password and name are required fields", response.path("message"));
    }
}