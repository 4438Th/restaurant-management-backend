package com.hth4438.restaurant_management_backend.common.constant.business;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum MenuCategoryStatus {
    DRAFT,
    ACTIVE,
    INACTIVE,
    DELETED;

    public boolean canDelete() {
        return this == INACTIVE || this == DRAFT;
    }

    public boolean canRestore() {
        return this == DELETED;
    }
}
