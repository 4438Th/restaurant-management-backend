package com.hth4438.restaurant_management_backend.modules.identity.mapper;

import com.hth4438.restaurant_management_backend.modules.identity.dto.request.UserCreateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.UserUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.response.UserResponse;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Permission;
import com.hth4438.restaurant_management_backend.modules.identity.entity.Role;
import com.hth4438.restaurant_management_backend.modules.identity.entity.User;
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
    @Mapping(target = "roles", source = "roles", qualifiedByName = "mapRolesSetToNamesSet")
    UserResponse toUserResponse(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    void updateUser(UserUpdateRequest request, @MappingTarget User user);

    @Named("mapRolesSetToNamesSet")
    default Set<String> mapRolesSetToNamesSet(Set<Role> roles) {
        if (roles == null) {
            return new HashSet<>();
        }
        return roles.stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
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