package vn.hcmute.web;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
class CurrentUser {
    @ModelAttribute
    void profile(Principal principal, Model model) {
        if (principal == null) return;
        users.findByUsername(principal.getName()).ifPresent(a -> {
            model.addAttribute("me", mapper.toDTO(a));
            model.addAttribute("admin", a.role.name.equals("ROLE_ADMIN"));
        });
    }

    private final UserRepository users;
    private final WebMapper mapper;

    CurrentUser(UserRepository users, WebMapper mapper) {
        this.users = users;
        this.mapper = mapper;
    }
}

@Controller
class HomeController {
    @org.springframework.beans.factory.annotation.Value("${app.custom-login:false}")
    private boolean custom;

    @GetMapping("/login")
    String login(Model model) {
        model.addAttribute("custom", custom);
        return "login";
    }

    @RequestMapping("/403")
    String denied() {
        return "403";
    }

    @GetMapping({"/admin", "/admin/dashboard", "/dashboard", "/"})
    String home() {
        return custom ? "custom-index" : "index";
    }
}
