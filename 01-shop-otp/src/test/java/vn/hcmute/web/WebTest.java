package vn.hcmute.web;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.*;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import jakarta.servlet.Filter;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

@org.springframework.test.context.TestExecutionListeners(
    org.springframework.test.context.support.DependencyInjectionTestExecutionListener.class)
@SpringBootTest(properties = {
    "spring.profiles.active=demo", "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.mail.username=test@example.com",
    "spring.datasource.username=sa", "spring.datasource.password=", "DEMO_PASSWORD=123456"
})
class WebTest {
    @org.springframework.boot.test.context.TestConfiguration
    static class MailConfig {
        @org.springframework.context.annotation.Bean
        Mailbox mailbox() {
            return new Mailbox();
        }
    }

    static class Mailbox extends org.springframework.mail.javamail.JavaMailSenderImpl {
        String code;

        @Override
        public void send(org.springframework.mail.SimpleMailMessage message) {
            var match = Pattern.compile("[0-9]{6}").matcher(message.getText());
            assertTrue(match.find());
            code = match.group();
        }
    }

    @Autowired Mailbox mailbox;
    @Autowired UserRepository users;
    @Autowired OtpRepository tokens;
    @Autowired ProductRepository products;

    @Test
    void registerAndReset() throws Exception {
        String email = "&email=student%40example.com";
        String registration = token("/register") + email + "&username=student&fullName=Student&password=old123";
        assertEquals(302, send("/register", registration).statusCode());
        Account a = users.findByUsername("student").orElseThrow();
        assertFalse(a.enabled);
        OtpToken first = tokens.findById("register:" + a.id).orElseThrow();
        first.expiresAt = java.time.Instant.now().minusSeconds(1);
        tokens.save(first);
        String verify = token("/verify-otp") + email;
        assertEquals(302, send("/resend-register-otp", verify).statusCode());
        assertEquals(302, send("/verify-otp", verify + "&code=" + mailbox.code).statusCode());
        assertTrue(users.findByUsername("student").orElseThrow().enabled);
        assertFalse(tokens.existsById(first.tokenKey));
        assertEquals(302, send("/forgot-password", token("/forgot-password") + email).statusCode());
        String reset = token("/reset-password") + email + "&password=new123&code=";
        send("/reset-password", reset + "000000");
        assertEquals(1, tokens.findById("reset:" + a.id).orElseThrow().attempts);
        assertEquals(302, send("/reset-password", reset + mailbox.code).statusCode());
        assertFalse(tokens.existsById("reset:" + a.id));
        send("/login", token("/login") + "&username=student&password=new123");
        assertTrue(send("/", null).body().contains("student"));
    }

    @Test
    void manageAccounts() throws Exception {
        send("/login", token("/login") + "&username=admin&password=123456");
        String form = token("/users/create") + "&username=helper&fullName=Helper&email=h%40example.com"
            + "&role=ROLE_USER&password=student123&enabled=true";
        assertEquals(302, send("/users/create", form).statusCode());
        Account a = users.findByUsername("helper").orElseThrow();
        assertTrue(send("/users?q=helper", null).body().contains("h@example.com"));
        String edit = "/users/edit/" + a.id;
        assertEquals(200, send(edit, null).statusCode());
        assertEquals(302, send(edit, form.replace("Helper", "Changed")).statusCode());
        assertEquals("Changed", users.findById(a.id).orElseThrow().fullName);
        assertEquals(302, send("/users/delete/" + a.id, token("/users")).statusCode());
        assertFalse(users.existsById(a.id));
    }

    @Test
    void productOwnership() throws Exception {
        send("/login", token("/login") + "&username=user01&password=123456");
        String form = token("/products/create") + "&name=Mine&price=20&userId=1";
        assertEquals(302, send("/products/create", form).statusCode());
        Product mine = products.findAll().stream().filter(p -> p.name.equals("Mine")).findFirst().orElseThrow();
        assertEquals("user01", mine.owner.username);
        assertEquals(302, send("/products/edit/" + mine.id, form.replace("Mine", "Updated")).statusCode());
        assertEquals("Updated", products.findById(mine.id).orElseThrow().name);
        assertEquals(302, send("/products/delete/" + mine.id, token("/")).statusCode());
        assertFalse(products.existsById(mine.id));
    }

    @Autowired WebApplicationContext context;
    @Autowired @Qualifier("springSecurityFilterChain") Filter security;
    MockHttpSession session = new MockHttpSession();
    record Result(int statusCode, String body) {}

    Result send(String path, String form) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(security).build();
        var request = form == null ? MockMvcRequestBuilders.get(path) : MockMvcRequestBuilders.post(path);
        if (form != null) {
            for (String pair : form.split("&")) {
                String[] parts = pair.split("=", 2);
                request.param(parts[0], URLDecoder.decode(parts[1], "UTF-8"));
            }
        }
        var response = mvc.perform(request.session(session)).andReturn().getResponse();
        return new Result(response.getStatus(), response.getContentAsString());
    }

    String token(String path) throws Exception {
        var response = send(path, null);
        assertEquals(200, response.statusCode());
        var m = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)").matcher(response.body());
        assertTrue(m.find());
        return "_csrf=" + URLEncoder.encode(m.group(1), "UTF-8");
    }

    @Test
    void userAccess() throws Exception {
        assertEquals(302, send("/", null).statusCode());
        assertEquals(302, send("/login", token("/login") + "&username=user01%40gmail.com&password=123456").statusCode());
        var home = send("/", null);
        assertEquals(200, home.statusCode());
        assertTrue(home.body().contains("user01"));
        assertEquals(403, send("/users", null).statusCode());
    }

    @Test
    void adminAccess() throws Exception {
        send("/login", token("/login") + "&username=admin&password=123456");
        assertEquals(200, send("/users", null).statusCode());
        String data = token("/products/create") + "&name=TestItem&price=45000&description=Sample&userId=1";
        assertEquals(302, send("/products/create", data).statusCode());
        assertTrue(send("/?q=TestItem", null).body().contains("TestItem"));
    }
}
