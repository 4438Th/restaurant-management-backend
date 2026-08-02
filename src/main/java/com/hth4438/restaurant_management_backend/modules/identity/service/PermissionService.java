package com.hth4438.restaurant_management_backend.modules.identity.service;

import com.hth4438.restaurant_management_backend.modules.identity.dto.request.PermissionCreateRequest;
import com.hth4438.restaurant_management_backend.common.dto.PageResponse;
import com.hth4438.restaurant_management_backend.modules.identity.dto.response.PermissionResponse;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Permission;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.identity.mapper.PermissionMapper;
import com.hth4438.restaurant_management_backend.modules.identity.repository.PermissionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class PermissionService {
    PermissionRepository permissionRepository;
    PermissionMapper permissionMapper;

    public PermissionResponse create(PermissionCreateRequest request) {
        if (permissionRepository.existsById(request.getName()))
            throw new AppException(ErrorCode.PERMISSION_NAME_ALREADY_EXISTS);
        var permission = permissionMapper.toPermission(request);
        return permissionMapper.toPermissionResponse(
                permissionRepository.save(permission)
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<PermissionResponse> getAll(int page, int size) {
        Page<Permission> permissionPage = permissionRepository.findAll(PageRequest.of(page - 1, size));
        List<PermissionResponse> permissionResponses = permissionPage.getContent().stream()
                .map(permissionMapper::toPermissionResponse)
                .toList();
        return PageResponse.of(permissionPage, permissionResponses);
    }

    @Transactional(readOnly = true)
    public PermissionResponse getPermission(String name) {
        return permissionMapper.toPermissionResponse(permissionRepository.findById(name)
                .orElseThrow(() -> new AppException(ErrorCode.PERMISSION_RECORD_NOT_FOUND)));
    }
}
