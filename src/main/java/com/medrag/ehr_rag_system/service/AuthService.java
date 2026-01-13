package com.medrag.ehr_rag_system.service;

import com.medrag.ehr_rag_system.dto.AuthRequest;
import com.medrag.ehr_rag_system.dto.AuthResponse;
import com.medrag.ehr_rag_system.dto.RegisterRequest;
import com.medrag.ehr_rag_system.entity.User;
import com.medrag.ehr_rag_system.repository.UserRepository;
import com.medrag.ehr_rag_system.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    // 1. REGISTER LOGIC
    public AuthResponse register(RegisterRequest request) {
        // Check if user already exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("User already exists");
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        // CRITICAL: We encrypt the password before saving!
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setEmail(request.getEmail());
        
        // Handle Role (Default to PATIENT if invalid)
        try {
            user.setRole(User.Role.valueOf(request.getRole().toUpperCase()));
        } catch (Exception e) {
            user.setRole(User.Role.PATIENT);
        }

        userRepository.save(user);

        // Generate Token immediately so they don't have to login again
        String token = jwtUtil.generateToken(user.getUsername());
        return new AuthResponse(token);
    }

    // 2. LOGIN LOGIC
    public AuthResponse login(AuthRequest request) {
        // This validates the username and password automatically
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        // If we get here, the user is valid. Generate token.
        String token = jwtUtil.generateToken(request.getUsername());
        return new AuthResponse(token);
    }
}