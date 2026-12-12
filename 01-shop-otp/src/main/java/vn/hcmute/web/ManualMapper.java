package vn.hcmute.web;

import org.springframework.stereotype.Component;

@Component
class ManualMapper implements WebMapper {
    public UserDTO toDTO(Account a) {
        return new UserDTO(a.id, a.username, a.email, a.fullName, a.images, a.enabled, a.role.name);
    }

    public Account toEntity(UserDTO dto) {
        Account a = new Account();
        a.id = dto.id();
        a.username = dto.username();
        a.email = dto.email();
        a.fullName = dto.fullName();
        a.images = dto.images();
        a.enabled = dto.enabled();
        return a;
    }

    public ProductDTO toDTO(Product a) {
        return new ProductDTO(a.id, a.name, a.description, a.price, a.imageUrl, a.owner.id, a.owner.username);
    }

    public Product toEntity(ProductDTO dto) {
        Product a = new Product();
        a.id = dto.id();
        a.name = dto.name();
        a.description = dto.description();
        a.price = dto.price();
        a.imageUrl = dto.imageUrl();
        return a;
    }
}
