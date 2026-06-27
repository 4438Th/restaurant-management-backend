package com.hth4438.restaurant_management_backend.modules.menu.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.MenuItemStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.MenuItemType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MenuItemUpdateRequest {
    @NotBlank(message = "FIELD_REQUIRED")
    @Size(max = 100, message = "Item name cannot exceed 100 characters")
    String itemName;
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    String description;
    @NotNull(message = "FIELD_REQUIRED")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    BigDecimal price;
    String imageUrl;
    @NotBlank(message = "FIELD_REQUIRED")
    @Size(max = 20, message = "Unit cannot exceed 20 characters")
    String unit;
    @NotNull(message = "FIELD_REQUIRED")
    MenuItemType type;
    @NotNull(message = "FIELD_REQUIRED")
    MenuItemStatus status;
//    @NotBlank(message = "FIELD_REQUIRED")
    String categoryId;
}
