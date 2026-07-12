package com.hth4438.restaurant_management_backend.modules.menu.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.DishStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.DishType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DishAnalyticsResponse {
    long totalDishes;
    Map<DishStatus, Long> totalByStatus;
    Map<DishType, Long> totalByType;
}
