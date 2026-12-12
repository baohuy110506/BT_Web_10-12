package vn.hcmute.web;

import jakarta.persistence.*;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;

@Entity
public class OtpToken {
    @Id
    public String tokenKey;
    public String hash;
    public Instant expiresAt;
    public int attempts;
    public Long accountId;
}

interface OtpRepository extends JpaRepository<OtpToken, String> {}
