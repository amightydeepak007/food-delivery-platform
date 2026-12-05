package com.microservices.food.service.impl;

import com.microservices.food.dto.UserRegisterRequest;
import com.microservices.food.entity.User;
import com.microservices.food.exception.ResourceNotFoundException;
import com.microservices.food.repository.UserRepository;
import com.microservices.food.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public User registerUser(UserRegisterRequest userRegisterRequest) {
        log.info("UserServiceImpl -> registerUser -> userRegisterRequest {}", userRegisterRequest);
        return userRepository.save(mapToUser(userRegisterRequest));
    }

    @Override
    public List<User> registerUser(List<UserRegisterRequest> userRegisterRequestList) throws Exception {
        log.info("UserServiceImpl -> registerUser -> userRegisterRequestList size : {}", userRegisterRequestList.size());
        return userRepository.saveAll(mapToUserList(userRegisterRequestList));
    }

    @Override
    public User findUserByUserName(String username) {
        return userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    @Override
    @Transactional
    public User updateUser(UUID id, UserRegisterRequest request) {
        log.info("UserService -> updateUser -> updating user id: {}", id);

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        // Update the fields with the new request data
        existingUser.setEmail(request.getEmail());
        existingUser.setUserName(request.getUserName());
        existingUser.setPasswordHash(request.getPassword()); // Note: Consider encoding this in production
        existingUser.setAddress(request.getAddress());

        // Save and return the updated user
        return userRepository.save(existingUser);
    }

    @Override
    @Transactional
    public void deleteUser(UUID id) {
        log.info("UserService -> deleteUser -> deleting user id: {}", id);

        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cannot delete. User not found with id: " + id);
        }

        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteUserByUserName(String userName) {
        log.info("UserService -> deleteUser -> deleting user userName: {}", userName);

        if (Objects.nonNull(userRepository.findByUserName(userName))) {
            throw new ResourceNotFoundException("Cannot delete. User not found with id: " + userName);
        }

        userRepository.deleteByUserName(userName);
    }

    private User mapToUser(UserRegisterRequest userRegisterRequest){
        return User.builder()
                .email(userRegisterRequest.getEmail())
                .userName(userRegisterRequest.getUserName())
                .passwordHash(userRegisterRequest.getPassword())
                .address(userRegisterRequest.getAddress())
                .build();
    }

    private List<User> mapToUserList(List<UserRegisterRequest> userRegisterRequestList) {
        if (userRegisterRequestList == null) {
            return Collections.emptyList();
        }

        return userRegisterRequestList.stream()
                .filter(Objects::nonNull)
                .map(request -> User.builder()
                        .email(request.getEmail())
                        .userName(request.getUserName())
                        .passwordHash(request.getPassword())
                        .address(request.getAddress())
                        .build())
                .toList();
    }
}
