package vn.hcmute.web;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
class AccountService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final WebMapper mapper;
    private final BCryptPasswordEncoder encoder;

    AccountService(UserRepository users, RoleRepository roles, WebMapper mapper, BCryptPasswordEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.mapper = mapper;
        this.encoder = encoder;
    }

    Account get(Long id) {
        return users.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
    }

    String encode(String password) {
        if (password.isBlank() || password.length() < 6 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Mật khẩu cần tối thiểu 6 ký tự và tối đa 72 byte.");
        return encoder.encode(password);
    }

    Account save(Long id, String username, String email, String fullName, String role, boolean enabled, String password) {
        email = email.trim().toLowerCase(Locale.ROOT);
        username = username.trim();
        if (!username.matches("[A-Za-z0-9_.-]{3,50}") || !email.matches("[^ @]+@[^ @]+[.][^ @]+")
                || fullName.isBlank() || fullName.length() > 150 || email.length() > 254)
            throw new IllegalArgumentException("Kiểm tra họ tên, tên đăng nhập và email.");
        if (users.findByUsername(username).filter(a -> !a.id.equals(id)).isPresent()
                || users.findByEmail(email).filter(a -> !a.id.equals(id)).isPresent())
            throw new IllegalArgumentException("Tên đăng nhập hoặc email đã tồn tại.");
        Account old = id == null ? null : get(id);
        Account a = mapper.toEntity(new UserDTO(id, username, email, fullName.trim(),
            old == null ? "/images/user.svg" : old.images, enabled, role));
        a.password = old != null && password.isEmpty() ? old.password : encode(password);
        a.role = roles.findByName(role).orElseThrow(() -> new IllegalArgumentException("Vai trò không hợp lệ."));
        return users.save(a);
    }
}
