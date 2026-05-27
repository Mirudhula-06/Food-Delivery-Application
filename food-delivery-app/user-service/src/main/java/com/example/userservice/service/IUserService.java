package com.example.userservice.service;

import com.example.userservice.dto.UserRegistrationRequest;
import com.example.userservice.dto.UserResponse;

public interface IUserService {
    UserResponse getUserById(Long userId);

    UserResponse registerUser(UserRegistrationRequest request);
}
