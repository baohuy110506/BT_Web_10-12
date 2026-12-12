package vn.hcmute.web;

import java.security.SecureRandom;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
class OtpService {
    private final OtpRepository tokens;
    private final JavaMailSender mail;
    private final BCryptPasswordEncoder encoder;
    private final String sender;
    private final boolean demo;
    private final SecureRandom random = new SecureRandom();

    OtpService(OtpRepository tokens, JavaMailSender mail, BCryptPasswordEncoder encoder,
               @Value("${spring.mail.username}") String sender, Environment env) {
        this.tokens = tokens;
        this.mail = mail;
        this.encoder = encoder;
        this.sender = sender;
        this.demo = env.matchesProfiles("demo");
    }

    synchronized void send(Account account, String purpose) {
        String key = purpose + ":" + account.id;
        OtpToken token = tokens.findById(key).orElseGet(OtpToken::new);
        if (token.expiresAt != null && token.expiresAt.isAfter(Instant.now().plusSeconds(240)))
            throw new IllegalArgumentException("Vui lòng chờ 60 giây trước khi gửi lại.");
        String code = Integer.toString(100000 + random.nextInt(900000));
        token.tokenKey = key;
        token.accountId = account.id;
        token.hash = encoder.encode(code);
        token.expiresAt = Instant.now().plusSeconds(300);
        token.attempts = 0;
        if (demo && sender.isBlank()) {
            System.out.println("DEMO OTP " + purpose + " " + account.email + " " + code);
        } else {
            if (sender.isBlank()) throw new IllegalArgumentException("Chưa cấu hình SMTP_USER và SMTP_PASSWORD.");
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(sender);
            message.setTo(account.email);
            message.setSubject(purpose.equals("register") ? "Xác nhận đăng ký" : "Đặt lại mật khẩu");
            message.setText("Mã xác nhận của bạn là " + code + ". Mã có hiệu lực trong 5 phút.");
            mail.send(message);
        }
        tokens.save(token);
    }

    synchronized void verify(Account account, String purpose, String code) {
        String key = purpose + ":" + account.id;
        OtpToken token = tokens.findById(key).orElseThrow(this::invalid);
        if (!token.expiresAt.isAfter(Instant.now()) || token.attempts >= 5) throw invalid();
        if (!code.matches("[0-9]{6}") || !encoder.matches(code, token.hash)) {
            token.attempts++;
            tokens.save(token);
            throw invalid();
        }
        tokens.delete(token);
    }

    private IllegalArgumentException invalid() {
        return new IllegalArgumentException("OTP sai, đã hết hạn hoặc đã dùng. Hãy yêu cầu mã mới nếu cần.");
    }
}
