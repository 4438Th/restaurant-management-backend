package com.hth4438.restaurant_management_backend.modules.menu.repository;

public interface MenuCategorySummaryProjection {
    Long getTotalDishes();
    String getCategoryId();
    String getCategoryName();
}
