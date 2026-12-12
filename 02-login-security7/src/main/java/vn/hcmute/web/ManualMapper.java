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
}
