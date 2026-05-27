package com.example.userservice.dto;

import lombok.Data;

@Data
public class UserRegistrationRequest {
    private long id;
    private String name;
    private String email;
    private String phone;
}
