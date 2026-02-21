package com.fitness.user.service;

import com.fitness.user.dto.RegisterRequest;
import com.fitness.user.dto.UserResponse;

public interface service {
    public UserResponse request(RegisterRequest registerRequest);
    public UserResponse getUser(String userId);
    Boolean existByUserId(String id);
}
