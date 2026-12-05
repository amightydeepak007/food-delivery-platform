package com.microservices.food.controller;

import com.microservices.food.dto.UserRegisterRequest;
import com.microservices.food.entity.User;
import com.microservices.food.repository.UserRepository;
import com.microservices.food.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@Slf4j
@RequiredArgsConstructor
class UserController {
    private final UserRepository repository;
    private final UserService userService;

    @PostMapping("/registerUser")
    public ResponseEntity<User> registerUser(@Valid @RequestBody UserRegisterRequest userRegisterRequest) throws Exception {
        log.info("UserController -> registerUser -> userRegisterRequest {}", userRegisterRequest);
        var savedUser = userService.registerUser(userRegisterRequest);
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }

    @PostMapping("/registerUsers")
    public ResponseEntity<List<User>> registerUsers(@Valid @RequestBody List<UserRegisterRequest> userRegisterRequestList) throws Exception {
        log.info("UserController -> registerUser -> userRegisterRequestList {}", userRegisterRequestList);
        var savedUsers = userService.registerUser(userRegisterRequestList);
        return new ResponseEntity<>(savedUsers, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable UUID userId, @Valid @RequestBody UserRegisterRequest userUpdateRequest) throws Exception {

        log.info("UserController -> updateUser -> id: {}, userUpdateRequest: {}", userId, userUpdateRequest);

        User updatedUser = userService.updateUser(userId, userUpdateRequest);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK); // 👈 Returns 200 OK
    }

    @DeleteMapping("/deleteUser/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID userId) throws Exception {

        log.info("UserController -> deleteUser -> userId: {}", userId);

        userService.deleteUser(userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/deleteUser/userName/{userName}")
    public ResponseEntity<Void> deleteUserByUserName(@PathVariable String userName) throws Exception {
        log.info("UserController -> deleteUserByUserName -> userName: {}", userName);

        userService.deleteUserByUserName(userName);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable UUID id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Profile missing"));
    }
}