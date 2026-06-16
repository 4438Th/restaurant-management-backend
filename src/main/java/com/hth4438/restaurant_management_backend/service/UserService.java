package com.hth4438.restaurant_management_backend.service;

import com.hth4438.restaurant_management_backend.common.constant.InitRole;
import com.hth4438.restaurant_management_backend.common.status.UserStatus;
import com.hth4438.restaurant_management_backend.dto.base.PageResponse;
import com.hth4438.restaurant_management_backend.dto.request.AssignRolesRequest;
import com.hth4438.restaurant_management_backend.dto.request.RemoveRolesRequest;
import com.hth4438.restaurant_management_backend.dto.request.UserCreateRequest;
import com.hth4438.restaurant_management_backend.dto.request.UserUpdateRequest;
import com.hth4438.restaurant_management_backend.dto.response.UserResponse;
import com.hth4438.restaurant_management_backend.entity.Role;
import com.hth4438.restaurant_management_backend.entity.User;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.mapper.UserMapper;
import com.hth4438.restaurant_management_backend.repository.RoleRepository;
import com.hth4438.restaurant_management_backend.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class UserService {
    UserRepository userRepository;
    UserMapper userMapper;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;

    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByUserName(request.getUserName()))
            throw new AppException(ErrorCode.USER_ALREADY_EXIST);
        var user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        var roles = fetchRoles(request.getRoles());
        if (roles.isEmpty()) {
            var defaultRole = roleRepository.findById(InitRole.USER_ROLE)
                    .orElseThrow(() -> new AppException(ErrorCode.ROLE_DOES_NOT_EXIST));
            roles.add(defaultRole);
        }
        user.setRoles(roles);
        return userMapper.toUserResponse(
                userRepository.save(user)
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAll(int page, int size) {
        Page<User> userPage = userRepository.findAll(PageRequest.of(page - 1, size));
        List<UserResponse> userResponses = userPage.getContent().stream()
                .map(userMapper::toUserResponse)
                .toList();
        return PageResponse.of(userPage, userResponses);
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(String userName) {
        return userMapper.toUserResponse(userRepository.findByUserName(userName)
                .orElseThrow(() -> new AppException(ErrorCode.USER_DOES_NOT_EXIST)));
    }

    public void delete(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_DOES_NOT_EXIST));
        String currentModifier = "ADMIN";
        user.setDeletedAt(Instant.now());
        user.setDeletedBy(currentModifier);
        user.setStatus(UserStatus.INACTIVE);
        userRepository.save(user);

    }
    public void restore(String id) {
        User user = userRepository.findByIdIncludeDeleted(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_DOES_NOT_EXIST));
        if (user.getDeletedAt() == null) {
            throw new AppException(ErrorCode.USER_NOT_DELETED_YET);
        }
        user.setDeletedAt(null);
        user.setDeletedBy(null);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    public UserResponse update(String id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_ALREADY_EXIST));
        userMapper.updateUser(request, user);
        user.setUpdatedAt(Instant.now());
        return userMapper.toUserResponse(
                userRepository.save(user)
        );
    }

    public UserResponse assignRoles(AssignRolesRequest request) {
        var user = userRepository.findByUserName(request.getUser())
                .orElseThrow(() -> new AppException(ErrorCode.USER_DOES_NOT_EXIST));
        var newRoles = fetchRoles(request.getRoles());
        user.getRoles().addAll(newRoles);
        user.setUpdatedAt(Instant.now());
        return userMapper.toUserResponse(
                userRepository.save(user)
        );
    }

    public UserResponse removeRoles(RemoveRolesRequest request) {
        var user = userRepository.findByUserName(request.getUser())
                .orElseThrow(() -> new AppException(ErrorCode.USER_DOES_NOT_EXIST));
        var removeRoles = fetchRoles(request.getRoles());
        user.getRoles().removeAll(removeRoles);
        user.setUpdatedAt(Instant.now());
        return userMapper.toUserResponse(
                userRepository.save(user)
        );
    }

    private Set<Role> fetchRoles(Set<String> roleNames) {
        if (CollectionUtils.isEmpty(roleNames))
            return new HashSet<>();
        var roles = roleRepository.findAllById(roleNames);
        if (roles.size() != roleNames.size())
            throw new AppException(ErrorCode.ROLE_DOES_NOT_EXIST);
        return new HashSet<>(roles);
    }
}
