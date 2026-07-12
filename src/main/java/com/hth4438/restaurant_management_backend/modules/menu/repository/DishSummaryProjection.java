package com.hth4438.restaurant_management_backend.modules.menu.repository;

public interface DishSummaryProjection {
    long getTotalCount();

    //    Status
    long getAvailableCount();

    long getArchivedCount();

    long getOutOfStockCount();

    long getDiscontinuedCount();

    long getDeletedCount();

    //    Type
    long getFoodCount();

    long getBeverageCount();

    long getOtherCount();
}
