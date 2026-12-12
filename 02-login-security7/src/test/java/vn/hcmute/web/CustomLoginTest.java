package vn.hcmute.web;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;
import static org.junit.jupiter.api.Assertions.*;

@TestPropertySource(properties = {"app.custom-login=true", "spring.datasource.url=jdbc:h2:mem:custom"})
class CustomLoginTest extends WebTest {
    @Test
    void emailLogin() throws Exception {
        send("/login", token("/login") + "&username=user01%40gmail.com&password=123456");
        var home = send("/", null);
        assertEquals(200, home.statusCode());
        assertTrue(home.body().contains("user01@gmail.com"));
        assertTrue(home.body().contains("/images/user.svg"));
    }
}
