package com.hth4438.restaurant_management_backend.modules.menu.mapper;

import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.DishResponse;
import com.hth4438.restaurant_management_backend.modules.menu.entity.Dish;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DishMapper {
    Dish toMenuItem(DishCreateRequest request);

    DishResponse toMenuItemResponse(Dish menuItem);

    void updateMenuItem(DishUpdateRequest request, @MappingTarget Dish menuItem);

}