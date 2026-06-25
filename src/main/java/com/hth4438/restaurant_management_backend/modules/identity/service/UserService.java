package com.hth4438.restaurant_management_backend.modules.identity.service;

import com.hth4438.restaurant_management_backend.common.constant.SystemAccount;
import com.hth4438.restaurant_management_backend.common.status.UserStatus;
import com.hth4438.restaurant_management_backend.common.dto.PageResponse;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.UserCreateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.UserUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.response.UserResponse;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Role;
import com.hth4438.restaurant_management_backend.modules.identity.entity.User;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.identity.mapper.UserMapper;
import com.hth4438.restaurant_management_backend.modules.identity.repository.RoleRepository;
import com.hth4438.restaurant_management_backend.modules.identity.repository.UserRepository;
import com.hth4438.restaurant_management_backend.modules.identity.repository.UserSpecification;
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
        if (userRepository.existsByEmail(request.getEmail()))
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber()))
            throw new AppException(ErrorCode.PHONE_ALREADY_EXISTS);
        var user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        var roles = fetchRoles(request.getRoles());
        if (roles.isEmpty())
            throw new AppException(ErrorCode.ROLE_NOT_FOUND);
        user.setRoles(roles);
        return userMapper.toUserResponse(userRepository.save(user));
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
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (userRepository.existsByEmailAndIdNot(request.getEmail(), id))
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        if (userRepository.existsByPhoneNumberAndIdNot(request.getPhoneNumber(), id))
            throw new AppException(ErrorCode.PHONE_ALREADY_EXISTS);
        userMapper.updateUser(request, user);
        if (request.getPassword() != null && !request.getPassword().isBlank())
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        var newRoles = fetchRoles(request.getRoles());
        user.setRoles(newRoles);
        user.setUpdatedAt(Instant.now());
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }

    public void delete(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (user.getUsername().equals(SystemAccount.ADMIN.getUsername()))
            throw new AppException(ErrorCode.USER_SYSTEM_PROTECTED);
        if (user.getStatus() == UserStatus.DELETED)
            throw new AppException(ErrorCode.USER_CANNOT_BE_DELETED);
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
        user.setStatus(UserStatus.PENDING);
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


    private Set<Role> fetchRoles(Set<String> roleNames) {
        if (CollectionUtils.isEmpty(roleNames)) return new HashSet<>();
        var roles = roleRepository.findAllById(roleNames);
        if (roles.size() != roleNames.size())
            throw new AppException(ErrorCode.ROLE_NOT_FOUND);
        return new HashSet<>(roles);
    }
}
