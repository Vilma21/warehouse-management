package com.warehouse.warehouse_management.service.serviceImpl;

import com.warehouse.warehouse_management.dto.user.UpdateUserRequest;
import com.warehouse.warehouse_management.dto.user.UserRequest;
import com.warehouse.warehouse_management.dto.user.UserResponse;
import com.warehouse.warehouse_management.entity.user.Role;
import com.warehouse.warehouse_management.entity.user.User;
import com.warehouse.warehouse_management.entity.user.UserRole;
import com.warehouse.warehouse_management.exception.DuplicateException;
import com.warehouse.warehouse_management.exception.ResourceNotFoundException;
import com.warehouse.warehouse_management.mapper.UserMapper;
import com.warehouse.warehouse_management.repository.RoleRepository;
import com.warehouse.warehouse_management.repository.UserRepository;
import com.warehouse.warehouse_management.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public UserResponse createUser(UserRequest request) {
        log.info("Creating user. username={}, email={}, roles={}",
                request.getUsername(), request.getEmail(), request.getRoles());
        validateCreateRequest(request);

        User user = userMapper.toEntity(
                request,
                passwordEncoder.encode(request.getPassword())
        );

        assignRoles(user, request.getRoles());

        User savedUser = userRepository.save(user);
        log.info("User created successfully. id={}, username={}, email={}",
                savedUser.getId(), savedUser.getUsername(), savedUser.getEmail());
        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        log.debug("Fetching all users");
        List<UserResponse> users = userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();

        log.debug("Fetched {} users", users.size());
        return users;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        log.debug("Fetching user by id={}", id);

        UserResponse response = userMapper.toResponse(findEnabledUserById(id));

        log.debug("User fetched successfully. id={}", id);
        return response;
    }

    @Override
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        log.info("Updating user. id={}, username={}, email={}, enabled={}, roles={}",
                id, request.getUsername(), request.getEmail(), request.getEnabled(), request.getRoles());

        User user = findEnabledUserById(id);

        updateUsername(user, request.getUsername());
        updateEmail(user, request.getEmail());

        if (request.getEnabled() != null) {
            user.setEnabled(request.getEnabled());
        }

        if (request.getRoles() != null) {
            syncRoles(user, request.getRoles());
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully. id={}, username={}, email={}, enabled={}",
                updatedUser.getId(), updatedUser.getUsername(), updatedUser.getEmail(), updatedUser.getEnabled());

        return userMapper.toResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        log.info("Deleting user. id={}", id);
        User user = findEnabledUserById(id);
        userRepository.delete(user);
        log.info("User deleted successfully. id={}, username={}, email={}",
                user.getId(), user.getUsername(), user.getEmail());
    }

    @Override
    public UserResponse disableUser(Long id) {
        log.info("Disabling user. id={}", id);
        User user = findUserById(id);

        user.setEnabled(false);

        for (UserRole userRole : user.getActiveUserRoles()) {
            userRole.disable();
        }

        User updatedUser = userRepository.save(user);
        log.info("User disabled successfully. id={}, username={}, email={}",
                updatedUser.getId(), updatedUser.getUsername(), updatedUser.getEmail());
        return userMapper.toResponse(updatedUser);
    }

    private User findEnabledUserById(Long id) {
        User user = findUserById(id);

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            log.warn("Active user not found. id={}", id);
            throw new ResourceNotFoundException("Active user not found with id: " + id);
        }

        return user;
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("User not found. id={}", id);
                    return new ResourceNotFoundException("User not found with id: " + id);
                });
    }

    private void validateCreateRequest(UserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("User creation failed: username already exists. username={}", request.getUsername());
            throw new DuplicateException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("User creation failed: email already exists. email={}", request.getEmail());
            throw new DuplicateException("Email already exists");
        }
    }

    private void updateUsername(User user, String newUsername) {
        if (newUsername == null || newUsername.equals(user.getUsername())) {
            return;
        }

        if (userRepository.existsByUsername(newUsername)) {
            log.warn("User update failed: username already exists. userId={}, newUsername={}",
                    user.getId(), newUsername);
            throw new DuplicateException("Username already exists");
        }

        log.debug("Updating username for userId={} from {} to {}",
                user.getId(), user.getUsername(), newUsername);
        user.setUsername(newUsername);
    }

    private void updateEmail(User user, String newEmail) {
        if (newEmail == null || newEmail.equals(user.getEmail())) {
            return;
        }

        if (userRepository.existsByEmail(newEmail)) {
            log.warn("User update failed: email already exists. userId={}, newEmail={}",
                    user.getId(), newEmail);
            throw new DuplicateException("Email already exists");
        }

        log.debug("Updating email for userId={} from {} to {}",
                user.getId(), user.getEmail(), newEmail);

        user.setEmail(newEmail);
    }

    private void assignRoles(User user, Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            log.debug("No roles provided for user username={}", user.getUsername());
            return;
        }

        log.debug("Assigning roles to user username={}. roles={}", user.getUsername(), roleNames);

        for (String roleName : roleNames) {
            Role role = getRoleByName(roleName);

            UserRole userRole = new UserRole();
            userRole.setRole(role);
            userRole.setActive(true);
            user.addUserRole(userRole);
        }
    }

    private Role getRoleByName(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> {
                    log.warn("Role not found. roleName={}", roleName);
                    return new ResourceNotFoundException("Role not found: " + roleName);
                });
    }

    private void syncRoles(User user, Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            return;
        }

        List<Role> requestedRoles = getRequestedRoles(roleNames);

        for (UserRole userRole : user.getActiveUserRoles()) {
            String currentRoleName = userRole.getRole().getName();

            if (roleNames.contains(currentRoleName)) {
                userRole.activate();
            } else {
                userRole.disable();
            }
        }

        for (Role requestedRole : requestedRoles) {
            if (!hasRoleAssignment(user, requestedRole.getName())) {
                UserRole newUserRole = new UserRole();
                newUserRole.setRole(requestedRole);
                newUserRole.setActive(true);
                user.addUserRole(newUserRole);
            }
        }
    }

    private List<Role> getRequestedRoles(Set<String> roleNames) {
        List<Role> requestedRoles = new ArrayList<>();

        for (String roleName : roleNames) {
            Role role = getRoleByName(roleName);
            requestedRoles.add(role);
        }

        return requestedRoles;
    }

    private boolean hasRoleAssignment(User user, String roleName) {
        for (UserRole userRole : user.getActiveUserRoles()) {
            if (userRole.getRole().getName().equals(roleName)) {
                return true;
            }
        }
        return false;
    }

}
