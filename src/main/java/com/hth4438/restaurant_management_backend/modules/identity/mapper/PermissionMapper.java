package com.hth4438.restaurant_management_backend.modules.identity.mapper;

import com.hth4438.restaurant_management_backend.modules.identity.dto.request.PermissionCreateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.response.PermissionResponse;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Permission;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionCreateRequest request);
    PermissionResponse toPermissionResponse(Permission permission);
}
