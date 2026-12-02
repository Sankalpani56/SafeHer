
package com.safeher.safeher.service;

import com.safeher.safeher.entity.User;
import com.safeher.safeher.repository.UserRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // Normalize email
        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException(
                    "Email address is required"
            );
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        // Find user from database
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Invalid email address or password"
                        )
                );

        // Validate user role
        String role = user.getRole();

        if (!"USER".equals(role) && !"ADMIN".equals(role)) {
            throw new UsernameNotFoundException(
                    "Invalid user account role"
            );
        }

        // Create Spring Security UserDetails
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(role)
                .build();
    }
}
