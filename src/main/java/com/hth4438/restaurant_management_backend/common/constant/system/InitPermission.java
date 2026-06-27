package com.hth4438.restaurant_management_backend.common.constant.system;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum InitPermission {
    CREATE_USER("CREATE_USER", "Permission to create new system users"),
    UPDATE_USER("UPDATE_USER", "Permission to update user profiles"),
    VIEW_USER("VIEW_USER", "Permission to view user details"),
    DELETE_USER("DELETE_USER", "Permission to soft-delete users"),
    MANAGE_ROLES("MANAGE_ROLES", "Permission to manage system roles and permissions"),
    CREATE_ORDER("CREATE_ORDER", "Permission to create restaurant orders"),
    MANAGE_MENU("MANAGE_MENU", "Permission to manage dishes, drinks, and categories");

    String name;
    String description;
}
