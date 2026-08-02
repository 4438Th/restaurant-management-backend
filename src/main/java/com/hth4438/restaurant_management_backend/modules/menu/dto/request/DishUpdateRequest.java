package com.hth4438.restaurant_management_backend.modules.menu.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.DishStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.DishType;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DishUpdateRequest {
    @Size(min = 2, max = 100, message = "DISH_NAME_SIZE_INVALID")
    String dishName;
    @Size(max = 500, message = "DESCRIPTION_SIZE_INVALID")
    String description;
    @DecimalMin(value = "0.0", inclusive = false, message = "DISH_PRICE_NEGATIVE")
    @DecimalMax(value = "999999999.0", message = "DISH_PRICE_EXCEEDED")
    BigDecimal price;
    String imageUrl;
    @Size(min = 1, max = 20, message = "UNIT_SIZE_INVALID")
    String unit;
    DishType type;
    DishStatus status;
    String categoryId;
}
