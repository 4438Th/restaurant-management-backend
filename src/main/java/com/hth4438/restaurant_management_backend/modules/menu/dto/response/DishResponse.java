package com.hth4438.restaurant_management_backend.modules.menu.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.MenuItemStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.MenuItemType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DishResponse {
    String id;
    String itemName;
    String description;
    BigDecimal price;
    String imageUrl;
    String unit;
    MenuItemStatus status;
    MenuItemType type;
    MenuCategoryInfo category;
}
