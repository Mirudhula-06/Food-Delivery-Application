package com.example.orderservice.service;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import org.springframework.stereotype.Service;


public interface OrderService {
    public OrderResponse createOrder(OrderRequest request);
}
