package vn.hcmute.web;

import jakarta.persistence.*;
import java.util.Optional;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;

@Entity
@Table(name = "users")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true, nullable = false)
    public String username;
    @Column(unique = true, nullable = false)
    public String email;
    public String password;
    public String fullName;
    public String images;
    public boolean enabled;
    public boolean pendingVerification;
    @ManyToOne(optional = false)
    public Role role;
}

interface UserRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUsername(String username);
    Optional<Account> findByEmail(String email);
    Page<Account> findByUsernameContainingIgnoreCaseOrFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
        String username, String fullName, String email, Pageable page);
}
