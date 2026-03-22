package com.warehouse.warehouse_management.serviceImpl;

import com.warehouse.warehouse_management.dto.user.UpdateUserRequest;
import com.warehouse.warehouse_management.dto.user.UserRequest;
import com.warehouse.warehouse_management.dto.user.UserResponse;
import com.warehouse.warehouse_management.entity.user.Role;
import com.warehouse.warehouse_management.entity.user.User;
import com.warehouse.warehouse_management.exception.DuplicateException;
import com.warehouse.warehouse_management.exception.ResourceNotFoundException;
import com.warehouse.warehouse_management.mapper.UserMapper;
import com.warehouse.warehouse_management.repository.RoleRepository;
import com.warehouse.warehouse_management.repository.UserRepository;
import com.warehouse.warehouse_management.service.serviceImpl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void createUser_shouldCreateUserSuccessfully() {
        UserRequest request = new UserRequest();
        request.setUsername("john");
        request.setEmail("john@mail.com");
        request.setPassword("123456");
        request.setRoles(Set.of("ADMIN"));

        User mappedUser = new User();
        mappedUser.setUsername("john");
        mappedUser.setEmail("john@mail.com");
        mappedUser.setUserRoles(new ArrayList<>());

        Role role = new Role();
        role.setName("ADMIN");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("john");
        savedUser.setEmail("john@mail.com");

        UserResponse response = new UserResponse();
        response.setId(1L);
        response.setUsername("john");
        response.setEmail("john@mail.com");

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("encoded-password");
        when(userMapper.toEntity(request, "encoded-password")).thenReturn(mappedUser);
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(role));
        when(userRepository.save(mappedUser)).thenReturn(savedUser);
        when(userMapper.toResponse(savedUser)).thenReturn(response);

        UserResponse result = userService.createUser(request);

        assertNotNull(result);
        assertEquals("john", result.getUsername());
        assertEquals("john@mail.com", result.getEmail());

        verify(passwordEncoder).encode("123456");
        verify(userRepository).save(mappedUser);
    }

    @Test
    void createUser_shouldThrowWhenUsernameExists() {
        UserRequest request = new UserRequest();
        request.setUsername("john");
        request.setEmail("john@mail.com");

        when(userRepository.existsByUsername("john")).thenReturn(true);

        assertThrows(DuplicateException.class, () -> userService.createUser(request));

        verify(userRepository, never()).save(any());
    }

    @Test
    void getUserById_shouldThrowWhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(1L));
    }

    @Test
    void updateUser_shouldThrowWhenEmailAlreadyExists() {
        User user = new User();
        user.setId(1L);
        user.setUsername("john");
        user.setEmail("old@mail.com");
        user.setEnabled(true);
        user.setUserRoles(new ArrayList<>());

        UpdateUserRequest request = new UpdateUserRequest();
        request.setEmail("new@mail.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("new@mail.com")).thenReturn(true);

        assertThrows(DuplicateException.class, () -> userService.updateUser(1L, request));
    }

    @Test
    void disableUser_shouldDisableUserSuccessfully() {
        User user = new User();
        user.setId(1L);
        user.setUsername("john");
        user.setEmail("john@mail.com");
        user.setEnabled(true);
        user.setUserRoles(new ArrayList<>());

        UserResponse response = new UserResponse();
        response.setId(1L);
        response.setUsername("john");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(response);

        UserResponse result = userService.disableUser(1L);

        assertFalse(user.getEnabled());
        assertNotNull(result);
        verify(userRepository).save(user);
    }
}
