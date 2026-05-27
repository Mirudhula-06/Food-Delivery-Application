package com.example.restaurantservice.repository;

import com.example.restaurantservice.entity.Restaurant;
import com.example.restaurantservice.service.IRestaurantService;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRestaurantRepository extends JpaRepository<Restaurant,Long> {
}
