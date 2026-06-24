package com.hth4438.restaurant_management_backend.mapper;

import com.hth4438.restaurant_management_backend.dto.request.UserCreateRequest;
import com.hth4438.restaurant_management_backend.dto.request.UserUpdateRequest;
import com.hth4438.restaurant_management_backend.dto.response.UserResponse;
import com.hth4438.restaurant_management_backend.entity.Permission;
import com.hth4438.restaurant_management_backend.entity.Role;
import com.hth4438.restaurant_management_backend.entity.User;
import org.mapstruct.*;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    User toUser(UserCreateRequest request);

    @Mapping(target = "permissions", source = "roles", qualifiedByName = "extractPermissions")
    @Mapping(target = "roles", source = "roles", qualifiedByName = "mapRolesToNames")
    UserResponse toUserResponse(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    void updateUser(UserUpdateRequest request, @MappingTarget User user);

    @Named("mapRolesToNames")
    default String mapRoleToString(Role role) {
        if (role == null) {
            return null;
        }
        return role.getName();
    }

    @Named("extractPermissions")
    default Set<String> extractPermissions(Set<Role> roles) {
        if (roles == null) {
            return new HashSet<>();
        }
        return roles.stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .collect(Collectors.toSet());
    }
}