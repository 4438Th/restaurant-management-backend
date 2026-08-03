package com.hth4438.restaurant_management_backend.modules.identity.service;

import com.hth4438.restaurant_management_backend.common.dto.request.OffsetPageRequest;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.common.util.PageUtils;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.RoleCreateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.response.RoleResponse;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Permission;
import com.hth4438.restaurant_management_backend.modules.identity.mapper.RoleMapper;
import com.hth4438.restaurant_management_backend.modules.identity.repository.PermissionRepository;
import com.hth4438.restaurant_management_backend.modules.identity.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.HashSet;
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
            throw new AppException(ErrorCode.ROLE_NAME_ALREADY_EXISTS);
        var role = roleMapper.toRole(request);
        role.setPermissions(fetchPermissions(request.getPermissions()));
        var savedRole = roleRepository.save(role);
        return roleMapper.toRoleResponse(
                roleRepository.findById(savedRole.getName()).orElseThrow()
        );
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<RoleResponse> getAll(OffsetPageRequest request) {
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        return PageUtils.toOffsetPage(roleRepository, null, pageable, roleMapper::toRoleResponse);
    }


    private Set<Permission> fetchPermissions(Set<String> permissionNames) {
        if (CollectionUtils.isEmpty(permissionNames))
            return new HashSet<>();
        var permissions = permissionRepository.findAllById(permissionNames);
        if (permissions.size() != permissionNames.size())
            throw new AppException(ErrorCode.PERMISSION_RECORD_NOT_FOUND);
        return new HashSet<>(permissions);
    }
}
