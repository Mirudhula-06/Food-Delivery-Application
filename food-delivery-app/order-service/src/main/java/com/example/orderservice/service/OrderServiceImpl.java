package com.example.orderservice.service;

import com.example.orderservice.client.RestaurantServiceClient;
import com.example.orderservice.client.UserServiceClient;
import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.OrderItemResponse;
import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.dto.external.MenuItem;
import com.example.orderservice.dto.external.RestaurantResponse;
import com.example.orderservice.dto.external.UserResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private UserServiceClient userServiceClient;// Feign client for the user service

    @Autowired
    private RestaurantServiceClient restaurantServiceClient;//Feign client for restaurant service

    @Autowired
    private OrderRepository orderRepository;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        // Step 1: Verify user exists by calling User Service
        UserResponse user = userServiceClient.getUserById(request.getUserId());

        // Step 2: Get restaurant with menu (SINGLE CALL - OPTIMIZED)
        RestaurantResponse restaurant = restaurantServiceClient.getRestaurantById(request.getRestaurantId());

        // Step 3: Create menu map for quick lookup
        var menuMap = restaurant.getMenu().stream()
                .collect(Collectors.toMap(MenuItem::getId, item -> item));

        // Step 4: Create order entity
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setRestaurantId(request.getRestaurantId());
        order.setDeliveryAddress(request.getDeliveryAddress());

        // Step 5: Validate and add order items
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.getItems()) {
            // Get menu item from map (no additional service call)
            MenuItem menuItem = menuMap.get(itemRequest.getItemId());

            if (menuItem == null) {
                throw new RuntimeException("Menu item not found: " + itemRequest.getItemName());
            }

            // Check if item belongs to this restaurant
            if (!menuItem.getRestaurantId().equals(request.getRestaurantId())) {
                throw new RuntimeException("Item " + itemRequest.getItemName() + " does not belong to this restaurant");
            }


            // Verify price matches (prevent price manipulation)
            if (!menuItem.getPrice().equals(itemRequest.getPrice())) {
                throw new RuntimeException("Price mismatch for item: " + itemRequest.getItemName());
            }

            OrderItem item = new OrderItem();
            item.setItemId(itemRequest.getItemId());
            item.setItemName(itemRequest.getItemName());
            item.setQuantity(itemRequest.getQuantity());
            item.setPrice(itemRequest.getPrice());

            BigDecimal itemTotal = itemRequest.getPrice()
                    .multiply(new BigDecimal(itemRequest.getQuantity()));
            item.setTotal(itemTotal);

            order.addItem(item);
            subtotal = subtotal.add(itemTotal);
        }

        // Step 6: Calculate totals
        order.setSubtotal(subtotal);

        BigDecimal total = subtotal;
        order.setTotal(total);

        // Step 7: Save order
        Order savedOrder = orderRepository.save(order);


        return mapToResponse(savedOrder, user);
    }
    private OrderResponse mapToResponse(Order order, UserResponse user) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setUserId(order.getUserId());
        response.setUserName(user.getName());
        response.setRestaurantId(order.getRestaurantId());
        response.setSubtotal(order.getSubtotal());
        response.setTotal(order.getTotal());
        response.setDeliveryAddress(order.getDeliveryAddress());

        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(this::mapItemToResponse)
                .collect(Collectors.toList());
        response.setItems(itemResponses);

        return response;
    }

    private OrderItemResponse mapItemToResponse(OrderItem item) {
        OrderItemResponse response = new OrderItemResponse();
        response.setItemId(item.getItemId());
        response.setItemName(item.getItemName());
        response.setQuantity(item.getQuantity());
        response.setPrice(item.getPrice());
        response.setTotal(item.getTotal());
        return response;
    }
}
