package com.hth4438.restaurant_management_backend.modules.menu.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MenuCategoryInfo {
    String id;
    String categoryName;
}
