package com.demoproject.authservice.service;


import com.demoproject.authservice.dto.AuthResponse;
import com.demoproject.authservice.dto.LoginRequest;
import com.demoproject.authservice.dto.RegisterRequest;
import com.demoproject.authservice.entity.Role;
import com.demoproject.authservice.entity.User;
import com.demoproject.authservice.repository.UserRepository;
import com.demoproject.authservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    public final JwtUtil jwtUtil;

    public void register(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Map roles from request to Role enum
        Set<Role> roles = new HashSet<>();
        for (String r : request.getRoles()) {
            roles.add(Role.fromStringIgnoreCase(r)); // ensure proper enum names
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(roles)
                .build();

        userRepository.save(user);
    }

    // Login (generate JWT)
    public AuthResponse login(LoginRequest request) {
        // Authenticate credentials
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        // Load user after successful authentication
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Convert Role enums to String set
        Set<String> roleStrings = user.getRoles()
                .stream()
                .map(Enum::name)
                .collect(Collectors.toSet());

        // Generate JWT using shared service
        String token = jwtUtil.generateToken(user.getUsername(), roleStrings);

        return AuthResponse.builder()
                .token(token)
                .build();
    }
}




