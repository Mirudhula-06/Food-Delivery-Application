package com.example.orderservice.dto.external;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MenuItem {
    private Long id;
    private Long restaurantId;
    private String name;
    private BigDecimal price;
    private Boolean available;
}
