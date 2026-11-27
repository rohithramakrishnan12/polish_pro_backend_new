package com.polishpro.backend.config;

import com.polishpro.backend.entity.Role;
import com.polishpro.backend.entity.User;
import com.polishpro.backend.entity.UserStatus;
import com.polishpro.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String email = "admin@polishpro.com";       // change to your email
        String password = "Admin@12345";            // change to your password

        if (userRepository.existsByEmail(email)) {
            return;
        }

        User admin = User.builder()
                .name("Admin")
                .email(email)
                .password(passwordEncoder.encode(password))   // stored as a BCrypt hash
                .phone("0000000000")
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        userRepository.save(admin);
        System.out.println("Admin account created: " + email);
    }
}