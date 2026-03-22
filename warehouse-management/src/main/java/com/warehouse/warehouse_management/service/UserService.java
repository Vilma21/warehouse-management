package com.warehouse.warehouse_management.service;

import com.warehouse.warehouse_management.dto.user.UpdateUserRequest;
import com.warehouse.warehouse_management.dto.user.UserRequest;
import com.warehouse.warehouse_management.dto.user.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserRequest request);
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long id);
    UserResponse updateUser(Long id, UpdateUserRequest request);
    void deleteUser(Long id);
    UserResponse disableUser(Long id);
}
