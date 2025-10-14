package com.example.fueltracker.service;

import com.example.fueltracker.controller.*;
import com.example.fueltracker.dto.*;
import com.example.fueltracker.entity.*;
import com.example.fueltracker.repository.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    public AuthenticationService(
            UserRepository userRepository,
            AuthenticationManager authenticationManager,
            PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserEntity signup(SignupRequest input) {
        UserEntity user = UserEntity.builder()
                .displayName(input.getDisplayName())
                .email(input.getEmail())
                .passwordHash(passwordEncoder.encode(input.getPassword()))
                .build();

        return userRepository.save(user);
    }

    public UserEntity authenticate(LoginRequest input) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.email(),
                        input.password()
                )
        );

        return userRepository.findByEmail(input.email())
                .orElseThrow();
    }
}
