package com.hth4438.restaurant_management_backend.modules.menu.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.DishStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.DishType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DishResponse {
    String id;
    String dishName;
    String description;
    BigDecimal price;
    String imageUrl;
    String unit;
    DishStatus status;
    DishType type;
    MenuCategoryInfo category;
    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;
    Instant deletedAt;
    String deletedBy;
}
