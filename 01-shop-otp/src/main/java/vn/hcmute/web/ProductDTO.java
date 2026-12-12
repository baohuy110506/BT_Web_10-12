package vn.hcmute.web;

import java.math.BigDecimal;

public record ProductDTO(Long id, String name, String description, BigDecimal price, String imageUrl, Long userId, String username) {}
