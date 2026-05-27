package com.example.restaurantservice.dto;

import com.example.restaurantservice.entity.MenuItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantResponse {
    private Long id;
    private String name;
    private String cuisine;
    private String address;
    private String phone;
    private BigDecimal rating;
    private Integer deliveryTime;
    private BigDecimal minOrder;
    private Boolean active;
    private List<MenuItem> menu;
}
