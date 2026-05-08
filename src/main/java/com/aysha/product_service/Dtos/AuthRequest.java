package com.aysha.product_service.Dtos;

import lombok.Data;

@Data
public class AuthRequest {

    private String username;
    private String password;
}