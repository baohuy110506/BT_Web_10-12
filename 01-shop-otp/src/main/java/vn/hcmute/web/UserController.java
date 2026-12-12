package vn.hcmute.web;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.*;

@Controller
@RequestMapping("/users")
class UserController {
    private final UserRepository users;
    private final ProductRepository products;
    private final WebMapper mapper;
    private final AccountService accounts;

    UserController(UserRepository users, ProductRepository products, WebMapper mapper, AccountService accounts) {
        this.users = users;
        this.products = products;
        this.mapper = mapper;
        this.accounts = accounts;
    }

    @GetMapping
    String list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page, Model model) {
        var items = users.findByUsernameContainingIgnoreCaseOrFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            q, q, q, PageRequest.of(Math.max(page, 0), 5, Sort.by("id"))).map(mapper::toDTO);
        Map<Long, Long> counts = new HashMap<>();
        items.forEach(a -> counts.put(a.id(), products.countByOwnerId(a.id())));
        model.addAttribute("counts", counts);
        model.addAttribute("items", items);
        model.addAttribute("total", users.count());
        model.addAttribute("q", q);
        return "users";
    }

    @GetMapping({"/create", "/edit/{id}"})
    String form(@PathVariable(required = false) Long id, Model model) {
        model.addAttribute("a", id == null ? new UserDTO(null, "", "", "", "", true, "ROLE_USER")
            : mapper.toDTO(accounts.get(id)));
        return "user-form";
    }

    @PostMapping({"/create", "/edit/{id}"})
    String save(@PathVariable(required = false) Long id, @RequestParam String username,
                @RequestParam String fullName, @RequestParam String email, @RequestParam String password,
                @RequestParam String role, @RequestParam(defaultValue = "false") boolean enabled,
                Principal principal) {
        if (id != null && accounts.get(id).username.equals(principal.getName())
                && (!enabled || !role.equals("ROLE_ADMIN") || !username.equals(principal.getName()))) {
            throw new IllegalArgumentException("Không thể tự khóa, đổi tên hoặc hạ quyền của mình.");
        }
        accounts.save(id, username, email, fullName, role, enabled, password);
        return "redirect:/users";
    }

    @PostMapping("/delete/{id}")
    String delete(@PathVariable Long id, Principal principal) {
        Account a = accounts.get(id);
        if (a.username.equals(principal.getName()) || products.countByOwnerId(id) > 0)
            throw new IllegalArgumentException("Không thể xóa chính mình hoặc người dùng còn sản phẩm.");
        users.delete(a);
        return "redirect:/users";
    }
}
