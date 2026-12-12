package vn.hcmute.web;

import jakarta.persistence.*;
import java.util.Optional;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;

@Entity
@Table(name = "roles")
public class Role {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true)
    public String name;
}

interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}
