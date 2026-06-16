package com.hth4438.restaurant_management_backend.mapper;

import com.hth4438.restaurant_management_backend.dto.request.PermissionCreateRequest;
import com.hth4438.restaurant_management_backend.dto.response.PermissionResponse;
import com.hth4438.restaurant_management_backend.entity.Permission;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionCreateRequest request);
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    PermissionResponse toPermissionResponse(Permission permission);
}
