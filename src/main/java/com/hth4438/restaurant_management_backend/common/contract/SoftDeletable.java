package com.hth4438.restaurant_management_backend.common.contract;

public interface SoftDeletable {
    boolean isDeleted();

    void softDelete();

    void restore();
}
