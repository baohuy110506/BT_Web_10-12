package vn.hcmute.web;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface GeneratedMapper extends WebMapper {
    @Mapping(target = "roleName", source = "role.name")
    UserDTO toDTO(Account a);

    @Mapping(target = "role", ignore = true)
    @Mapping(target = "password", ignore = true)
    Account toEntity(UserDTO dto);

}
