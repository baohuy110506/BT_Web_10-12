package vn.hcmute.web;

import java.math.BigDecimal;

public record UserDTO(Long id, String username, String email, String fullName, String images, boolean enabled, String roleName) {}
