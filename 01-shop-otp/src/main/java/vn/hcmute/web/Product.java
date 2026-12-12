package vn.hcmute.web;

import jakarta.persistence.*;
import java.util.Optional;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String name;
    @Column(length = 2000)
    public String description;
    public BigDecimal price;
    public String imageUrl;
    public String publicId;
    @ManyToOne(optional = false)
    public Account owner;
}

interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable page);
    long countByOwnerId(Long id);
    Page<Product> findByOwnerIdAndNameContainingIgnoreCase(Long id, String name, Pageable page);
}
