package com.hth4438.restaurant_management_backend.common.constant.business;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum MenuItemStatus {
    ARCHIVED("ARCHIVED", "Draft or hidden from the menu"),
    AVAILABLE("AVAILABLE", "Item is ready to be ordered"),
    OUT_OF_STOCK("OUT_OF_STOCK", "Temporarily out of ingredients or unavailable"),
    DISCONTINUED("DISCONTINUED", "Permanently removed from the menu"),
    DELETED("DELETED", "Menu item is deleted"),
    ;
    String status;
    String description;
}
