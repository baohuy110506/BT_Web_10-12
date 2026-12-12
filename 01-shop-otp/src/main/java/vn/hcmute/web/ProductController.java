package vn.hcmute.web;

import java.math.BigDecimal;
import java.security.Principal;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

@Controller
class ProductController {
    private final ProductRepository products;
    private final UserRepository users;
    private final WebMapper mapper;
    private final ImageService images;

    ProductController(ProductRepository products, UserRepository users, WebMapper mapper, ImageService images) {
        this.products = products;
        this.users = users;
        this.mapper = mapper;
        this.images = images;
    }

    @GetMapping({"/", "/products"})
    String list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page,
                Principal principal, Model model) {
        Pageable paging = PageRequest.of(Math.max(0, page), 5, Sort.by("id").descending());
        Account me = users.findByUsername(principal.getName()).orElseThrow();
        Page<Product> items = me.role.name.equals("ROLE_ADMIN")
            ? products.findByNameContainingIgnoreCase(q, paging)
            : products.findByOwnerIdAndNameContainingIgnoreCase(me.id, q, paging);
        model.addAttribute("items", items.map(mapper::toDTO));
        model.addAttribute("totalUsers", users.count());
        model.addAttribute("q", q);
        return "index";
    }

    private Product load(Long id, Principal principal) {
        Product p = products.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Account me = users.findByUsername(principal.getName()).orElseThrow();
        if (!me.role.name.equals("ROLE_ADMIN") && !me.id.equals(p.owner.id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return p;
    }

    @GetMapping({"/products/create", "/products/edit/{id}"})
    String form(@PathVariable(required = false) Long id, Principal principal, Model model) {
        model.addAttribute("p", id == null ? new Product() : load(id, principal));
        if (Boolean.TRUE.equals(model.getAttribute("admin"))) model.addAttribute("owners", users.findAll());
        return "product-form";
    }

    @PostMapping({"/products/create", "/products/edit/{id}"})
    String save(@PathVariable(required = false) Long id, Principal principal,
                @RequestParam String name, @RequestParam BigDecimal price,
                @RequestParam(defaultValue = "") String description,
                @RequestParam(required = false) Long userId,
                @RequestParam(required = false) MultipartFile image) {
        if (name.isBlank() || name.length() > 255 || price.signum() < 0 || description.length() > 2000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dữ liệu sản phẩm không hợp lệ");
        Product p = id == null ? new Product() : load(id, principal);
        Account me = users.findByUsername(principal.getName()).orElseThrow();
        Account owner = me.role.name.equals("ROLE_ADMIN") && userId != null
            ? users.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST)) : me;
        Product updated = mapper.toEntity(new ProductDTO(id, name.trim(), description, price, p.imageUrl, owner.id, owner.username));
        updated.owner = owner;
        updated.publicId = p.publicId;
        if (image != null && !image.isEmpty()) images.upload(updated, image);
        products.save(updated);
        if (!java.util.Objects.equals(updated.publicId, p.publicId)) images.delete(p.publicId);
        return "redirect:/";
    }

    @PostMapping("/products/delete/{id}")
    String delete(@PathVariable Long id, Principal principal) {
        Product p = load(id, principal);
        products.delete(p);
        images.delete(p.publicId);
        return "redirect:/";
    }
}
