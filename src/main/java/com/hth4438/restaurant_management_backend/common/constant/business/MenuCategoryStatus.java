package com.hth4438.restaurant_management_backend.common.constant.business;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum MenuCategoryStatus {
    DRAFT("DRAFT", "Category is under configuration and hidden from the menu"),
    ACTIVE("ACTIVE", "Category and its items are visible and available for ordering"),
    INACTIVE("INACTIVE", "Category is temporarily disabled, hiding all its containing items"),
    DELETED("DELETED", "Menu category is deleted");
    ;
    String status;
    String description;
}
