package com.hth4438.restaurant_management_backend.modules.identity.service;

import com.hth4438.restaurant_management_backend.common.base.BaseServiceImpl;
import com.hth4438.restaurant_management_backend.common.constant.business.UserStatus;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.core.seeding.preset.SystemAccount;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.UserCreateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.UserFilterRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.UserUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.response.UserResponse;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Role;
import com.hth4438.restaurant_management_backend.modules.identity.entity.User;
import com.hth4438.restaurant_management_backend.modules.identity.mapper.UserMapper;
import com.hth4438.restaurant_management_backend.modules.identity.repository.RoleRepository;
import com.hth4438.restaurant_management_backend.modules.identity.repository.UserRepository;
import com.hth4438.restaurant_management_backend.modules.identity.repository.UserSpecification;
import jakarta.persistence.EntityManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.Session;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class UserService extends BaseServiceImpl<User, UserResponse, String> {

    UserRepository userRepository;
    UserMapper userMapper;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;
    EntityManager entityManager;

    @Override
    protected JpaRepository<User, String> getRepository() {
        return userRepository;
    }

    @Override
    protected JpaSpecificationExecutor<User> getSpecExecutor() {
        return userRepository;
    }

    @Override
    protected UserResponse toDto(User entity) {
        return userMapper.toUserResponse(entity);
    }

    @Override
    protected String getIdFieldName() {
        return "id";
    }

    @Override
    protected String rootIdExtractor(User entity) {
        return entity.getId();
    }

    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername()))
            throw new AppException(ErrorCode.USER_USERNAME_ALREADY_EXISTS);
        if (userRepository.existsByEmail(request.getEmail()))
            throw new AppException(ErrorCode.USER_EMAIL_ALREADY_EXISTS);
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber()))
            throw new AppException(ErrorCode.USER_PHONE_ALREADY_EXISTS);
        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        Set<Role> roles = fetchRoles(request.getRoles());
        if (roles.isEmpty())
            throw new AppException(ErrorCode.ROLE_RECORD_NOT_FOUND);
        user.setRoles(roles);
        return userMapper.toUserResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<UserResponse> getAll(UserFilterRequest request) {
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());

        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<User> spec = Specification.where(UserSpecification.hasStatus(request.getStatus()))
                .and(UserSpecification.hasSearchText(request.getSearch()))
                .and(UserSpecification.hasRole(request.getRole()));

        return getOffsetPage(spec, pageable);
    }

    public UserResponse update(String id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_PROFILE_NOT_FOUND));
        if (userRepository.existsByEmailAndIdNot(request.getEmail(), id))
            throw new AppException(ErrorCode.USER_EMAIL_ALREADY_EXISTS);
        if (userRepository.existsByPhoneNumberAndIdNot(request.getPhoneNumber(), id))
            throw new AppException(ErrorCode.USER_PHONE_ALREADY_EXISTS);
        userMapper.updateUser(request, user);
        if (request.getPassword() != null && !request.getPassword().isBlank())
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        Set<Role> newRoles = fetchRoles(request.getRoles());
        user.setRoles(newRoles);
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }

    @Override
    public void delete(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_PROFILE_NOT_FOUND));
        if (user.getUsername().equals(SystemAccount.ADMIN.getUsername()))
            throw new AppException(ErrorCode.USER_DELETE_SYSTEM_PROTECTED);
        if (user.getStatus() == UserStatus.DELETED)
            throw new AppException(ErrorCode.USER_STATUS_INVALID_FOR_DELETION);
        super.delete(id);
    }

    public void restore(String id) {
        User user = userRepository.findByIdIncludeDeleted(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_PROFILE_NOT_FOUND));

        if (user.getDeletedAt() == null) {
            throw new AppException(ErrorCode.USER_STATUS_INVALID_FOR_RESTORATION);
        }

        user.restoreEntityState();

        userRepository.saveAndFlush(user);
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<UserResponse> getTrash(UserFilterRequest request) {
        entityManager.unwrap(Session.class).disableFilter("excludeDeletedUserFilter");
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Page<User> trashPage = userRepository.findTrashWithFilter(request.getSearch(), pageable);

        List<UserResponse> responses = trashPage.getContent().stream()
                .map(userMapper::toUserResponse)
                .toList();

        return OffsetPageResponse.of(trashPage, responses);
    }

    private Set<Role> fetchRoles(Set<String> roleNames) {
        if (CollectionUtils.isEmpty(roleNames)) return new HashSet<>();
        List<Role> roles = roleRepository.findAllById(roleNames);
        if (roles.size() != roleNames.size())
            throw new AppException(ErrorCode.ROLE_RECORD_NOT_FOUND);
        return new HashSet<>(roles);
    }
}