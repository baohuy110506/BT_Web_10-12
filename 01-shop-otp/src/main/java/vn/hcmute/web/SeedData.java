package vn.hcmute.web;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
class SeedData {
    @Bean
    CommandLineRunner seed(UserRepository users, RoleRepository roles, BCryptPasswordEncoder encoder,
                           @org.springframework.beans.factory.annotation.Value("${DEMO_PASSWORD:123456}") String password) {
        return args -> {
            for (String name : new String[]{"ROLE_ADMIN", "ROLE_USER"}) {
                if (roles.findByName(name).isEmpty()) {
                    Role role = new Role();
                    role.name = name;
                    roles.save(role);
                }
            }
            if (users.count() != 0) return;
            for (String login : new String[]{"admin", "user01"}) {
                boolean admin = login.equals("admin");
                Account a = new Account();
                a.username = login;
                a.email = admin ? "admin@example.com" : "user01@gmail.com";
                a.fullName = admin ? "Nguyễn Bảo Huy" : "Nguyễn Hữu Trung";
                a.images = "/images/user.svg";
                a.password = encoder.encode(password);
                a.enabled = true;
                a.role = roles.findByName(admin ? "ROLE_ADMIN" : "ROLE_USER").orElseThrow();
                users.save(a);
            }
        };
    }
}
