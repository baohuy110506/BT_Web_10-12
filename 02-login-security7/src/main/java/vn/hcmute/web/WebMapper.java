package vn.hcmute.web;

public interface WebMapper {
    UserDTO toDTO(Account a);
    Account toEntity(UserDTO dto);
}
