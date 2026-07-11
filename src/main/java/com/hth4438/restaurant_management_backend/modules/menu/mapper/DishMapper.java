package com.hth4438.restaurant_management_backend.modules.menu.mapper;

import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.DishResponse;
import com.hth4438.restaurant_management_backend.modules.menu.entity.Dish;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DishMapper {
    @Mapping(target = "category.id", source = "categoryId")
    Dish toDish(DishCreateRequest request);


    @Mapping(target = "category.id", source = "category.id")
    @Mapping(target = "category.categoryName", source = "category.categoryName")
    DishResponse toDishResponse(Dish dish);


    @Mapping(target = "category.id", source = "categoryId")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateDish(DishUpdateRequest request, @MappingTarget Dish dish);
}