package vn.hcmute.web;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {
    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    nz.net.ultraq.thymeleaf.layoutdialect.LayoutDialect layoutDialect() {
        return new nz.net.ultraq.thymeleaf.layoutdialect.LayoutDialect();
    }

    @Bean
    UserDetailsService accounts(UserRepository users) {
        return login -> {
            Account a = users.findByUsername(login).or(() -> users.findByEmail(login))
                .orElseThrow(() -> new UsernameNotFoundException(login));
            return User.withUsername(a.username).password(a.password)
                .authorities(a.role.name).disabled(!a.enabled).build();
        };
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(r -> r
                .requestMatchers("/login", "/style.css", "/images/**", "/error", "/403",
                    "/register", "/verify-otp", "/resend-register-otp", "/forgot-password", "/reset-password").permitAll()
                .requestMatchers("/admin/**", "/users/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?logout"))
            .exceptionHandling(e -> e.accessDeniedPage("/403")).build();
    }
}
