package com.hth4438.restaurant_management_backend.modules.menu.dto.request;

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
public class DishCreateRequest {
    @NotBlank(message = "FIELD_REQUIRED")
    @Size(min = 2, max = 100, message = "DISH_NAME_SIZE_INVALID")
    String dishName;
    @Size(max = 500, message = "DESCRIPTION_SIZE_INVALID")
    String description;
    @NotNull(message = "FIELD_REQUIRED")
    @DecimalMin(value = "0.0", inclusive = false, message = "DISH_PRICE_NEGATIVE")
    @DecimalMax(value = "999999999.0", message = "DISH_PRICE_EXCEEDED")
    BigDecimal price;
    @NotBlank(message = "FIELD_REQUIRED")
    String imageUrl;
    @NotBlank(message = "FIELD_REQUIRED")
    @Size(min = 1, max = 20, message = "UNIT_SIZE_INVALID")
    String unit;
    @NotNull(message = "FIELD_REQUIRED")
    DishType type;
    @NotBlank(message = "FIELD_REQUIRED")
    String categoryId;
}
