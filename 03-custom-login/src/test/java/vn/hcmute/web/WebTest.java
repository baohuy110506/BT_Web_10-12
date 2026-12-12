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
    "spring.datasource.username=sa", "spring.datasource.password=", "DEMO_PASSWORD=123456"
})
class WebTest {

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
        assertEquals(403, send("/admin/dashboard", null).statusCode());
    }

    @Test
    void adminAccess() throws Exception {
        send("/login", token("/login") + "&username=admin&password=123456");
        assertEquals(200, send("/admin/dashboard", null).statusCode());
        
    }
}
