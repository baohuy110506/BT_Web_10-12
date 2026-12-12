package vn.hcmute.web;

import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class AuthController {
    private final UserRepository users;
    private final AccountService accounts;
    private final OtpService otp;

    AuthController(UserRepository users, AccountService accounts, OtpService otp) {
        this.users = users;
        this.accounts = accounts;
        this.otp = otp;
    }

    @GetMapping("/register")
    String register() { return "register"; }

    @GetMapping("/verify-otp")
    String verify() { return "verify-otp"; }

    @GetMapping("/forgot-password")
    String forgot() { return "forgot-password"; }

    @GetMapping("/reset-password")
    String reset() { return "reset-password"; }

    private Account lookup(String email, boolean enabled) {
        return users.findByEmail(email.trim().toLowerCase(Locale.ROOT))
            .filter(a -> a.enabled == enabled && (enabled || a.pendingVerification))
            .orElseThrow(() -> new IllegalArgumentException("Email không hợp lệ cho thao tác này."));
    }

    @PostMapping("/register")
    String register(@RequestParam String username, @RequestParam String email, @RequestParam String fullName,
                    @RequestParam String password, RedirectAttributes redirect) {
        Account account = accounts.save(null, username, email, fullName, "ROLE_USER", false, password);
        account.pendingVerification = true;
        users.save(account);
        otp.send(account, "register");
        redirect.addFlashAttribute("email", account.email);
        return "redirect:/verify-otp";
    }

    @PostMapping("/resend-register-otp")
    String resend(@RequestParam String email, RedirectAttributes redirect) {
        otp.send(lookup(email, false), "register");
        redirect.addFlashAttribute("email", email);
        redirect.addFlashAttribute("message", "Đã gửi lại mã.");
        return "redirect:/verify-otp";
    }

    @PostMapping("/verify-otp")
    String verify(@RequestParam String email, @RequestParam String code, RedirectAttributes redirect) {
        Account a = lookup(email, false);
        otp.verify(a, "register", code);
        a.enabled = true;
        a.pendingVerification = false;
        users.save(a);
        redirect.addFlashAttribute("message", "Đã kích hoạt tài khoản.");
        return "redirect:/login";
    }

    @PostMapping("/forgot-password")
    String forgot(@RequestParam String email, RedirectAttributes redirect) {
        users.findByEmail(email.trim().toLowerCase(Locale.ROOT)).filter(a -> a.enabled)
            .ifPresent(a -> otp.send(a, "reset"));
        redirect.addFlashAttribute("email", email);
        redirect.addFlashAttribute("message", "Nếu tài khoản hợp lệ, mã đã được gửi.");
        return "redirect:/reset-password";
    }

    @PostMapping("/reset-password")
    String reset(@RequestParam String email, @RequestParam String code,
                 @RequestParam String password, RedirectAttributes redirect) {
        Account a = lookup(email, true);
        String encoded = accounts.encode(password);
        otp.verify(a, "reset", code);
        a.password = encoded;
        users.save(a);
        redirect.addFlashAttribute("message", "Đã đổi mật khẩu.");
        return "redirect:/login";
    }
}

@ControllerAdvice
class FormErrors {
    @ExceptionHandler(IllegalArgumentException.class)
    String invalid(IllegalArgumentException error, Model model) {
        model.addAttribute("message", error.getMessage());
        return "problem";
    }

    @ExceptionHandler(org.springframework.mail.MailException.class)
    String mail(Model model) {
        model.addAttribute("message", "Không gửi được email. Kiểm tra SMTP rồi yêu cầu gửi lại mã.");
        return "problem";
    }
}
