package com.hth4438.restaurant_management_backend.common.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum InitPermission {
    CREATE_USER("CREATE_USER"),
    UPDATE_USER("UPDATE_USER"),
    VIEW_USER("VIEW_USER"),
    DELETE_USER("DELETE_USER"),
    MANAGE_ROLES("MANAGE_ROLES"),
    CREATE_ORDER("CREATE_ORDER"),
    MANAGE_MENU("MANAGE_MENU");
    String name;
}
