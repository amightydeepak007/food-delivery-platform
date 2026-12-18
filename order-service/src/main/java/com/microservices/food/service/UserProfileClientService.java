package com.microservices.food.service;

import com.microservices.food.dto.UserProfile;

import java.util.UUID;

public interface UserProfileClientService {
    UserProfile fetchUserProfile(UUID userId);
}