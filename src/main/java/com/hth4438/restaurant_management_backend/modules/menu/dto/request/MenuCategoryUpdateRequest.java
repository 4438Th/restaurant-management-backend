package com.hth4438.restaurant_management_backend.modules.menu.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.MenuCategoryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MenuCategoryUpdateRequest {
    @Size(min = 2, max = 100, message = "MENU_CATEGORY_NAME_INVALID_SIZE")
    String categoryName;
    @Size(max = 500, message = "DESCRIPTION_INVALID_SIZE")
    String description;
    MenuCategoryStatus status;
}
