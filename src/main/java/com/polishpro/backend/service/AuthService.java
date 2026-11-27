package com.polishpro.backend.service;

import com.polishpro.backend.dto.*;
import com.polishpro.backend.entity.*;
import com.polishpro.backend.repository.ProviderProfileRepository;
import com.polishpro.backend.repository.UserRepository;
import com.polishpro.backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ProviderProfileRepository providerProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public String registerCustomer(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email()))
            throw new IllegalStateException("Email already registered");

        User user = User.builder()
                .name(req.name())
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .phone(req.phone())
                .role(Role.CUSTOMER)
                .status(UserStatus.ACTIVE)
                .build();
        userRepository.save(user);
        return "Customer registered successfully";
    }

    @Transactional
    public String registerProvider(ProviderRegisterRequest req) {
        if (userRepository.existsByEmail(req.email()))
            throw new IllegalStateException("Email already registered");

        User user = User.builder()
                .name(req.name())
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .phone(req.phone())
                .role(Role.PROVIDER)
                .status(UserStatus.PENDING)
                .build();
        userRepository.save(user);

        providerProfileRepository.save(ProviderProfile.builder()
                .user(user)
                .experienceYears(req.experienceYears())
                .location(req.location())
                .build());
        return "Registered. Waiting for admin approval";
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), user.getPassword()))
            throw new BadCredentialsException("Invalid email or password");

        // Admins must use the admin login page
        if (user.getRole() == Role.ADMIN)
            throw new BadCredentialsException("Invalid email or password");

        if (user.getStatus() == UserStatus.PENDING)
            throw new AccessDeniedException("Your account is waiting for admin approval");
        if (user.getStatus() == UserStatus.REJECTED)
            throw new AccessDeniedException("Your account was rejected");

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, user.getName(), user.getEmail(), user.getRole().name());
    }

    public AuthResponse adminLogin(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), user.getPassword())
                || user.getRole() != Role.ADMIN)
            throw new BadCredentialsException("Invalid email or password");

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, user.getName(), user.getEmail(), user.getRole().name());
    }
}