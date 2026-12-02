
package com.safeher.safeher.service;

import com.safeher.safeher.entity.User;
import com.safeher.safeher.repository.UserRepository;
import com.safeher.safeher.repository.EmergencyContactRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final EmergencyContactRepository contactRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            EmergencyContactRepository contactRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.contactRepository = contactRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register New User
    @Transactional
    public User registerUser(User user) {

        // Clean user input
        user.setFullName(user.getFullName().trim());

        String email = normalizeEmail(user.getEmail());
        user.setEmail(email);

        if (user.getPhoneNumber() != null) {
            String phone = user.getPhoneNumber().trim();

            user.setPhoneNumber(
                    phone.isEmpty() ? null : phone
            );
        }

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException(
                    "Email already exists!"
            );
        }

        // Always assign USER role during registration
        user.setRole("USER");

        // Encrypt password using BCrypt
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        return userRepository.save(user);
    }

    // Login Validation
    public boolean loginUser(String email, String password) {

        Optional<User> user =
                userRepository.findByEmail(normalizeEmail(email));

        if (user.isPresent()) {
            return passwordEncoder.matches(
                    password,
                    user.get().getPassword()
            );
        }

        return false;
    }

    // Find User By Email
    public Optional<User> getUserByEmail(String email) {

        return userRepository.findByEmail(
                normalizeEmail(email)
        );
    }

    // Delete User
    @Transactional
    public void deleteUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found!")
                );

        // Protect Admin Account
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException(
                    "Admin accounts cannot be deleted!"
            );
        }

        // Delete user's emergency contacts first
        contactRepository.deleteByUser_Id(userId);

        // Delete user
        userRepository.delete(user);
    }

    // Normalize Email
    private String normalizeEmail(String email) {

        if (email == null) {
            return "";
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}
