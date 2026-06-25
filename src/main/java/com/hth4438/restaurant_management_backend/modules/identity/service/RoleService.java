package com.hth4438.restaurant_management_backend.modules.identity.service;

import com.hth4438.restaurant_management_backend.common.dto.PageResponse;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.AssignPermissionsRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.RemovePermissionsRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.RoleCreateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.response.RoleResponse;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Permission;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Role;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.identity.mapper.RoleMapper;
import com.hth4438.restaurant_management_backend.modules.identity.repository.PermissionRepository;
import com.hth4438.restaurant_management_backend.modules.identity.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
public class RoleService {
    RoleRepository roleRepository;
    RoleMapper roleMapper;
    PermissionRepository permissionRepository;

    public RoleResponse create(RoleCreateRequest request) {
        if (roleRepository.existsById(request.getName()))
            throw new AppException(ErrorCode.ROLE_ALREADY_EXISTS);
        var role = roleMapper.toRole(request);
        role.setPermissions(fetchPermissions(request.getPermissions()));
        var savedRole = roleRepository.save(role);
        return roleMapper.toRoleResponse(
                roleRepository.findById(savedRole.getName()).orElseThrow()
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<RoleResponse> getAll(int page, int size) {
        Page<Role> rolePage = roleRepository.findAll(PageRequest.of(page - 1, size));
        List<RoleResponse> roleResponses = rolePage.getContent().stream()
                .map(roleMapper::toRoleResponse)
                .toList();
        return PageResponse.of(rolePage, roleResponses);
    }

    @Transactional(readOnly = true)
    public RoleResponse getRole(String name) {
        return roleMapper.toRoleResponse(roleRepository.findById(name)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND)));
    }

    public RoleResponse assignPermissions(AssignPermissionsRequest request) {
        var role = roleRepository.findById(request.getRole())
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
        var newPermissions = fetchPermissions(request.getPermissions());
        role.getPermissions().addAll(newPermissions);
        role.setUpdatedAt(Instant.now());
        return roleMapper.toRoleResponse(
                roleRepository.save(role)
        );
    }

    public RoleResponse removePermissions(RemovePermissionsRequest request) {
        var role = roleRepository.findById(request.getRole())
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));
        var removePermissions = fetchPermissions(request.getPermissions());
        role.getPermissions().removeAll(removePermissions);
        role.setUpdatedAt(Instant.now());
        return roleMapper.toRoleResponse(
                roleRepository.save(role)
        );
    }

    private Set<Permission> fetchPermissions(Set<String> permissionNames) {
        if (CollectionUtils.isEmpty(permissionNames))
            return new HashSet<>();
        var permissions = permissionRepository.findAllById(permissionNames);
        if (permissions.size() != permissionNames.size())
            throw new AppException(ErrorCode.PERMISSION_NOT_FOUND);
        return new HashSet<>(permissions);
    }
}
