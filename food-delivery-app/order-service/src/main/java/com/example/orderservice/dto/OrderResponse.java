package com.example.orderservice.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
@Data
public class OrderResponse {
    private Long id;
    private Long userId;
    private String userName;
    private Long restaurantId;
    private List<OrderItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal total;
    private String deliveryAddress;
}
