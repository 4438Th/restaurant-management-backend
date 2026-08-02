package com.hth4438.restaurant_management_backend.common.constant.business;

public enum DishStatus {
    DELETED,
    ARCHIVED,
    AVAILABLE,
    OUT_OF_STOCK,
    DISCONTINUED;

    public boolean canDelete() {
        return this != DELETED && this != AVAILABLE;
    }

    public boolean canRestore() {
        return this == DELETED;
    }
}
