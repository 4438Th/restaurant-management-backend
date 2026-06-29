package com.hth4438.restaurant_management_backend.modules.menu.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.MenuCategoryStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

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
}
