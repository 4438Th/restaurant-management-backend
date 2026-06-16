package com.hth4438.restaurant_management_backend.mapper;

import com.hth4438.restaurant_management_backend.dto.request.RoleCreateRequest;
import com.hth4438.restaurant_management_backend.dto.response.RoleResponse;
import com.hth4438.restaurant_management_backend.entity.Permission;
import com.hth4438.restaurant_management_backend.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleCreateRequest request);

    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    RoleResponse toRoleResponse(Role role);

    default String mapPermissionToString(Permission permission) {
        if (permission == null) {
            return null;
        }
        return permission.getName();
    }
}
