package com.auth.service;

import com.auth.dto.UpdateProfileRequest;
import com.auth.dto.UpdateRolesRequest;
import com.auth.dto.UserResponse;
import com.auth.entity.Role;
import com.auth.entity.User;
import com.auth.exception.AuthException;
import com.auth.repository.RoleRepository;
import com.auth.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuthService authService;

    public UserService(UserRepository userRepository,
            RoleRepository roleRepository,
            AuthService authService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        User user = findUserByEmail(email);
        return UserResponse.fromUser(user);
    }

    @Transactional
    public UserResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = findUserByEmail(email);

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getEnableTwoFactor() != null) {
            user.setTwoFactorEnabled(request.getEnableTwoFactor());
        }

        user = userRepository.save(user);
        return UserResponse.fromUser(user);
    }

    // ==================== Admin Operations ====================

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(UserResponse::fromUser);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = findUserById(id);
        return UserResponse.fromUser(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = findUserById(id);
        userRepository.delete(user);
    }

    @Transactional
    public UserResponse unlockUser(Long id) {
        User user = findUserById(id);
        authService.unlockAccount(user);
        return UserResponse.fromUser(user);
    }

    @Transactional
    public UserResponse enableUser(Long id) {
        User user = findUserById(id);
        user.setEnabled(true);
        user = userRepository.save(user);
        return UserResponse.fromUser(user);
    }

    @Transactional
    public UserResponse disableUser(Long id) {
        User user = findUserById(id);
        user.setEnabled(false);
        user = userRepository.save(user);
        return UserResponse.fromUser(user);
    }

    @Transactional
    public UserResponse updateRoles(Long id, UpdateRolesRequest request) {
        User user = findUserById(id);

        Set<Role> newRoles = new HashSet<>();
        for (String roleName : request.getRoles()) {
            Role.RoleName roleEnum;
            try {
                roleEnum = Role.RoleName.valueOf(roleName);
            } catch (IllegalArgumentException e) {
                throw new AuthException("Invalid role: " + roleName);
            }

            Role role = roleRepository.findByName(roleEnum)
                    .orElseThrow(() -> new AuthException("Role not found: " + roleName));
            newRoles.add(role);
        }

        user.setRoles(newRoles);
        user = userRepository.save(user);
        return UserResponse.fromUser(user);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthException("User not found"));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new AuthException("User not found with id: " + id));
    }
}
