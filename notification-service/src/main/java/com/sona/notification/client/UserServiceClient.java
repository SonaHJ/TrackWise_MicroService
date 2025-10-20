package com.sona.notification.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(name = "user-service", url = "${user.service.url}")
public interface UserServiceClient {
    @GetMapping("/users/{userId}")
    UserResponse getUserById(@PathVariable("userId") Integer userId);
    @PostMapping("/users/batch")
    Map<Long, UserResponse> getUsersByIds(@RequestBody List<Long> userIds);

    record UserResponse(Integer id, String email, String username) {}
}
