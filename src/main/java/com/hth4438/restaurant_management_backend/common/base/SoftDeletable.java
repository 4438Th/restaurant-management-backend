package com.hth4438.restaurant_management_backend.common.base;

public interface SoftDeletable {
    boolean isDeletedEntity();

    void applySoftDeleteState();

    void restoreEntityState();
}
