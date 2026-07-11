package com.hth4438.restaurant_management_backend.modules.menu.mapper;

import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuCategoryCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuCategoryUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.MenuCategoryResponse;
import com.hth4438.restaurant_management_backend.modules.menu.entity.MenuCategory;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MenuCategoryMapper {
    MenuCategory toMenuCategory(MenuCategoryCreateRequest request);

    MenuCategoryResponse toMenuCategoryResponse(MenuCategory menuCategory);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateMenuCategory(MenuCategoryUpdateRequest request, @MappingTarget MenuCategory menuCategory);


}