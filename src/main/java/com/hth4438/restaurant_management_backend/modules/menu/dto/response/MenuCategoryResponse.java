package com.hth4438.restaurant_management_backend.modules.menu.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.MenuCategoryStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MenuCategoryResponse {
    String id;
    String categoryName;
    String description;
    MenuCategoryStatus status;
    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;
    Instant deletedAt;
    String deletedBy;
}
