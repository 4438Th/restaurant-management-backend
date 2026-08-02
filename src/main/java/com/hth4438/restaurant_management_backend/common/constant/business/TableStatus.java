package com.hth4438.restaurant_management_backend.common.constant.business;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum TableStatus {
    AVAILABLE,
    OCCUPIED,
    RESERVED,
    MAINTENANCE,
    DELETED;

    public boolean canDelete() {
        return this == MAINTENANCE;
    }

    public boolean canRestore() {
        return this == DELETED;
    }
}
