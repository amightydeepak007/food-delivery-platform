package com.microservices.food.controller;

import com.microservices.food.domain.User;
import com.microservices.food.dto.CreateUserRequest;
import com.microservices.food.dto.UserProfileResponse;
import com.microservices.food.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<UserProfileResponse> registerUser(@Valid @RequestBody CreateUserRequest req) {
        User user = User.builder()
                .userName(req.userName())
                .email(req.email())
                .passwordHash(req.password())
                .mobileNumber(req.mobileNumber())
                .address(req.address())
                .active(true)
                .build();

        userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UserProfileResponse(user.getUserId(), user.getUserName(), user.getEmail(), user.getMobileNumber()));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserProfileResponse> getUserProfile(@PathVariable String userId) {
        return userRepository.findById(userId)
                .filter(User::isActive)
                .map(user -> ResponseEntity.ok(new UserProfileResponse(
                        user.getUserId(), user.getUserName(), user.getEmail(), user.getMobileNumber())))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<UserProfileResponse>> getAllUsers() {
        List<UserProfileResponse> users = userRepository.findAll().stream()
                .filter(User::isActive)
                .map(u -> new UserProfileResponse(u.getUserId(), u.getUserName(), u.getEmail(), u.getMobileNumber()))
                .toList();
        return ResponseEntity.ok(users);
    }

}
