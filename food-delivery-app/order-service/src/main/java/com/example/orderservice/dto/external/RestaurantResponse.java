package com.example.orderservice.dto.external;

import lombok.Data;

import java.util.List;
@Data
public class RestaurantResponse {
    private Long id;
    private String name;
    private String cuisine;
    private Boolean active;
    private List<MenuItem> menu;
}
