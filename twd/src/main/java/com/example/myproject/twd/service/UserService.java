package com.example.myproject.twd.service;

import com.example.myproject.twd.entity.User;
import com.example.myproject.twd.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CustomerSyncService customerSyncService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this(userRepository, null);
    }

    @Autowired
    public UserService(UserRepository userRepository, CustomerSyncService customerSyncService) {
        this.userRepository = userRepository;
        this.customerSyncService = customerSyncService;
    }

    public String register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            return "Username already exists!";
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            return "Email already exists!";
        }
        // BCrypt Password Hashing
        user.setPassword(encoder.encode(user.getPassword()));
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(LocalDateTime.now());
        }
        User saved = userRepository.save(user);
        if (customerSyncService != null && !"ROLE_ADMIN".equalsIgnoreCase(saved.getRole())) {
            String displayName = saved.getFullName() != null && !saved.getFullName().isBlank()
                    ? saved.getFullName()
                    : saved.getUsername();
            customerSyncService.upsertCustomer(
                    displayName, saved.getEmail(), saved.getPhoneNumber(), null, null, false);
        }
        return "success";
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user != null && encoder.matches(password, user.getPassword())) {
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
            return user;
        }
        return null;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public boolean isAdmin(String username) {
        return username != null && userRepository.findByUsername(username)
                .map(user -> "ROLE_ADMIN".equals(user.getRole()))
                .orElse(false);
    }

    public long getTotalUsersCount() {
        return userRepository.count();
    }

    public User updateProfile(Long userId, String fullName, String email, String phoneNumber) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User account not found."));
        String normalizedEmail = email != null ? email.trim().toLowerCase(Locale.ROOT) : "";
        if (normalizedEmail.isEmpty()) {
            throw new IllegalArgumentException("Email address is required.");
        }
        Optional<User> existingEmail = userRepository.findByEmail(normalizedEmail);
        if (existingEmail.isPresent() && !existingEmail.get().getId().equals(userId)) {
            throw new IllegalArgumentException("Email already exists!");
        }
        user.setFullName(fullName != null && !fullName.trim().isEmpty() ? fullName.trim() : null);
        user.setEmail(normalizedEmail);
        user.setPhoneNumber(phoneNumber != null && !phoneNumber.trim().isEmpty() ? phoneNumber.trim() : null);
        User saved = userRepository.save(user);
        if (customerSyncService != null && !"ROLE_ADMIN".equalsIgnoreCase(saved.getRole())) {
            String displayName = saved.getFullName() != null && !saved.getFullName().isBlank()
                    ? saved.getFullName()
                    : saved.getUsername();
            customerSyncService.upsertCustomer(
                    displayName, saved.getEmail(), saved.getPhoneNumber(), null, null, true);
        }
        return saved;
    }

    public void changePassword(Long userId, String currentPassword, String newPassword, String confirmPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User account not found."));
        if (currentPassword == null || !encoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters!");
        }
        if (confirmPassword == null || !newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("New passwords do not match!");
        }
        user.setPassword(encoder.encode(newPassword));
        userRepository.save(user);
    }
}
