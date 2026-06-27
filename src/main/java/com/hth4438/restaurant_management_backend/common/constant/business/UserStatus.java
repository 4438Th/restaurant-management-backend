package com.hth4438.restaurant_management_backend.common.constant.business;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum UserStatus {
    PENDING("PENDING","Awaiting activation"),
    ACTIVE("ACTIVE", "Account is active"),
    INACTIVE("INACTIVE", "Account is deactivated"),
    DELETED("DELETED", "Account is deleted"),
    ;
    String status;
    String description;
}
