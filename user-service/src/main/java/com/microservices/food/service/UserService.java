package com.microservices.food.service;

import com.microservices.food.dto.UserRegisterRequest;
import com.microservices.food.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    User registerUser(UserRegisterRequest request) throws Exception;
    List<User> registerUser(List<UserRegisterRequest> userRegisterRequestList) throws Exception;
    User findUserByUserName(String username);
    User updateUser(UUID userId, UserRegisterRequest userUpdateRequest) throws Exception;
    void deleteUser(UUID userId) throws Exception;
    void deleteUserByUserName(String userName) throws Exception;
}
