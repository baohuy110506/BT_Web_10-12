package vn.hcmute.web;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface GeneratedMapper extends WebMapper {
    @Mapping(target = "roleName", source = "role.name")
    UserDTO toDTO(Account a);

    @Mapping(target = "role", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "pendingVerification", ignore = true)
    Account toEntity(UserDTO dto);

    @Mapping(target = "userId", source = "owner.id")
    @Mapping(target = "username", source = "owner.username")
    ProductDTO toDTO(Product a);

    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    Product toEntity(ProductDTO dto);

}
