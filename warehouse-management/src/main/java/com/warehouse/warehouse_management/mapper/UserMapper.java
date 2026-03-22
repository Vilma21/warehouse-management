package com.warehouse.warehouse_management.mapper;

import com.warehouse.warehouse_management.dto.user.UserRequest;
import com.warehouse.warehouse_management.dto.user.UserResponse;
import com.warehouse.warehouse_management.entity.user.User;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserMapper {

    public User toEntity(UserRequest request, String encodedPassword) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(encodedPassword);
        user.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
        return user;
    }

    public UserResponse toResponse(User user) {
        Set<String> roles = user.getActiveUserRoles().stream()
                .filter(ur -> Boolean.TRUE.equals(ur.getActive()))
                .map(ur -> ur.getRole().getName())
                .collect(Collectors.toSet());

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .enabled(user.getEnabled())
                .roles(roles)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
