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
import com.hth4438.restaurant_management_backend.repository.specification.UserSpecification;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
        if (userRepository.existsByUsername(request.getUsername()))
            throw new AppException(ErrorCode.USER_ALREADY_EXISTS);
        var user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        var roles = fetchRoles(request.getRoles());
        if (roles.isEmpty()) {
            var defaultRole = roleRepository.findById(InitRole.USER)
                    .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
            roles.add(defaultRole);
        }
        user.setRoles(roles);
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAll(int page, int size, String search, String status) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Specification<User> spec = Specification.where(UserSpecification.hasStatus(status))
                .and(UserSpecification.hasSearchText(search));
        Page<User> userPage = userRepository.findAll(spec, pageable);
        List<UserResponse> userResponses = userPage.getContent()
                .stream()
                .map(userMapper::toUserResponse)
                .toList();
        return PageResponse.of(userPage, userResponses);
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(String userName) {
        return userMapper.toUserResponse(userRepository.findByUsername(userName)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND)));
    }

    public UserResponse update(String id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_ALREADY_EXISTS));
        userMapper.updateUser(request, user);
        user.setUpdatedAt(Instant.now());
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }

    public void delete(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (user.getStatus() == UserStatus.DELETED) {
            throw new AppException(ErrorCode.USER_CANNOT_BE_DELETED);
        }
        user.setStatus(UserStatus.DELETED);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentModifier = (authentication != null &&
                authentication.isAuthenticated() &&
                !(authentication instanceof AnonymousAuthenticationToken))
                ? authentication.getName()
                : "ANONYMOUS";
        user.setDeletedAt(Instant.now());
        user.setDeletedBy(currentModifier);
        userRepository.saveAndFlush(user);
    }

    public void restore(String id) {
        User user = userRepository.findByIdIncludeDeleted(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (user.getDeletedAt() == null) {
            throw new AppException(ErrorCode.USER_NOT_DELETED);
        }
        user.setDeletedAt(null);
        user.setDeletedBy(null);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.saveAndFlush(user);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getTrash(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<User> trashPage = userRepository.findTrashWithFilter(search, pageable);
        List<UserResponse> userResponses = trashPage.getContent()
                .stream()
                .map(userMapper::toUserResponse)
                .toList();
        return PageResponse.of(trashPage, userResponses);
    }

    public UserResponse activate(String id) {
        var user = userRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (user.getDeletedAt() != null) {
            throw new AppException(ErrorCode.USER_ALREADY_DELETED);
        }
        if (user.getStatus() == UserStatus.ACTIVE) {
            throw new AppException(ErrorCode.USER_CANNOT_BE_ACTIVATED);
        }
        user.setStatus(UserStatus.ACTIVE);
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }

    public UserResponse block(String id) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new AppException(ErrorCode.USER_ALREADY_BLOCKED);
        }
        user.setStatus(UserStatus.INACTIVE);
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }

    public UserResponse assignRoles(AssignRolesRequest request) {
        var user = userRepository.findByUsername(request.getUser())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        var newRoles = fetchRoles(request.getRoles());
        user.getRoles().addAll(newRoles);
        user.setUpdatedAt(Instant.now());
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }

    public UserResponse removeRoles(RemoveRolesRequest request) {
        var user = userRepository.findByUsername(request.getUser())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        var removeRoles = fetchRoles(request.getRoles());
        user.getRoles().removeAll(removeRoles);
        user.setUpdatedAt(Instant.now());
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }

    private Set<Role> fetchRoles(Set<String> roleNames) {
        if (CollectionUtils.isEmpty(roleNames)) return new HashSet<>();
        var roles = roleRepository.findAllById(roleNames);
        if (roles.size() != roleNames.size())
            throw new AppException(ErrorCode.ROLE_NOT_FOUND);
        return new HashSet<>(roles);
    }
}
