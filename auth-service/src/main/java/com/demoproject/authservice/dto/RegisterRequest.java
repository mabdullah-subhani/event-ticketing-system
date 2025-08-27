package com.demoproject.authservice.dto;

import lombok.*;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {
    private String username;
    private String password;
    private Set<String> roles; // single role at signup (e.g. ROLE_USER)

}
