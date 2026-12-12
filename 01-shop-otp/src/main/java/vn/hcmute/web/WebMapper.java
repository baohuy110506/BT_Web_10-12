package vn.hcmute.web;

public interface WebMapper {
    UserDTO toDTO(Account a);
    Account toEntity(UserDTO dto);
    ProductDTO toDTO(Product a);
    Product toEntity(ProductDTO dto);
}
