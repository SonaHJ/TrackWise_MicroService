package com.sona.user.service;

import com.sona.user.controller.UserController;
import com.sona.user.dto.UserProfileResponse;
import com.sona.user.entity.User;
import com.sona.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {
    
    private final UserRepository userRepository;

    public UserProfileResponse findByUsername(String username) {
        Optional<User> user =  userRepository.findByUsername(username);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found with username: " + username);
        }

        return toUserProfileResponse(user.get());
    }

    @Transactional(readOnly = true)
    public List<UserProfileResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toUserProfileResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return toUserProfileResponse(user);
    }
    
    @Transactional(readOnly = true)
    public Map<Long, UserProfileResponse> getUsersByIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(
                    User::getId,
                    this::toUserProfileResponse,
                    (existing, replacement) -> existing
                ));
    }

    public UserProfileResponse toUserProfileResponse(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
        );
    }
}
