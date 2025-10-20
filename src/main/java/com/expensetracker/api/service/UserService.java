package com.expensetracker.api.service;

import com.expensetracker.api.model.UserAccount;
import com.expensetracker.api.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserAccount registerUser(String email, String name, String rawPassword) {
        if (!StringUtils.hasText(email) || !StringUtils.hasText(name) || !StringUtils.hasText(rawPassword)) {
            throw new IllegalArgumentException("Email, name, and password are required");
        }
        String normalizedEmail = email.trim().toLowerCase();
        userRepository.findByEmail(normalizedEmail).ifPresent(existing -> {
            throw new IllegalArgumentException("Email already registered");
        });
        Instant now = Instant.now();
        UserAccount user = new UserAccount();
        user.setEmail(normalizedEmail);
        user.setName(name.trim());
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return userRepository.insert(user);
    }

    public Optional<UserAccount> findByEmail(String email) {
        if (!StringUtils.hasText(email)) {
            return Optional.empty();
        }
        return userRepository.findByEmail(email.trim().toLowerCase());
    }

    public Optional<UserAccount> findById(String id) {
        if (!StringUtils.hasText(id)) {
            return Optional.empty();
        }
        return userRepository.findById(id);
    }
}
