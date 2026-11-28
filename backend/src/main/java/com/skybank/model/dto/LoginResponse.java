package com.skybank.model.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private String username;
    private String role;
    private Long customerId;
    private String name;
    private long expiresIn;
}
