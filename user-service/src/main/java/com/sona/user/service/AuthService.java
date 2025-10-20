package com.sona.user.service;

import com.sona.user.entity.User;
import com.sona.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sona.user.dto.UserRegistration;

import java.util.Collections;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String name) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(name)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + name));
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.emptyList()
        );
    }

    @Transactional
    public User registerUser(UserRegistration userRegistration) {
        try {
            log.info("Registering new user: {}", userRegistration.getUsername());
            
            if (userRegistration.getUsername() == null || userRegistration.getUsername().trim().isEmpty()) {
                throw new IllegalArgumentException("Username cannot be empty");
            }
            
            if (userRegistration.getPassword() == null || userRegistration.getPassword().trim().isEmpty()) {
                throw new IllegalArgumentException("Password cannot be empty");
            }
            
            if (userRepository.existsByUsername(userRegistration.getUsername())) {
                log.warn("Registration failed - username already exists: {}", userRegistration.getUsername());
                throw new IllegalStateException("Username is already taken");
            }
            
            if (userRepository.existsByEmail(userRegistration.getEmail())) {
                log.warn("Registration failed - email already in use: {}", userRegistration.getEmail());
                throw new IllegalStateException("Email is already in use");
            }

            User user = new User();
            user.setUsername(userRegistration.getUsername().trim());
            user.setEmail(userRegistration.getEmail().trim());
            user.setPassword(passwordEncoder.encode(userRegistration.getPassword()));
            user.setActive(true);
            
            User savedUser = userRepository.save(user);
            log.info("User registered successfully: {}", savedUser.getUsername());
            return savedUser;
        } catch (Exception e) {
            log.error("Error during user registration: {}", e.getMessage(), e);
            throw e;
        }
    }
}
