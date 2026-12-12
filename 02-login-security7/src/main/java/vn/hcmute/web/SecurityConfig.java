package vn.hcmute.web;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {
    @Bean
    @org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "app.custom-login", havingValue = "true")
    nz.net.ultraq.thymeleaf.layoutdialect.LayoutDialect layoutDialect() {
        return new nz.net.ultraq.thymeleaf.layoutdialect.LayoutDialect();
    }

    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    UserDetailsService accounts(UserRepository users, @org.springframework.beans.factory.annotation.Value("${app.custom-login:false}") boolean custom) {
        return login -> {
            Account a = users.findByUsername(login)
                .or(() -> custom ? users.findByEmail(login) : java.util.Optional.empty())
                .orElseThrow(() -> new UsernameNotFoundException(login));
            return User.withUsername(a.username).password(a.password)
                .authorities(a.role.name).disabled(!a.enabled).build();
        };
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(r -> r
                .requestMatchers("/login", "/style.css", "/images/**", "/error", "/403").permitAll()
                .requestMatchers("/admin/**", "/dashboard").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?logout"))
            .exceptionHandling(e -> e.accessDeniedPage("/403")).build();
    }
}
