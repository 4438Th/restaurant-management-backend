package com.hth4438.restaurant_management_backend.modules.menu.mapper;

import com.hth4438.restaurant_management_backend.modules.identity.entity.Role;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuCategoryCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuCategoryUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.MenuCategoryResponse;
import com.hth4438.restaurant_management_backend.modules.menu.entity.MenuCategory;
import com.hth4438.restaurant_management_backend.modules.menu.entity.MenuItem;
import org.mapstruct.*;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MenuCategoryMapper {
    MenuCategory toMenuCategory(MenuCategoryCreateRequest request);

    MenuCategoryResponse toMenuCategoryResponse(MenuCategory menuCategory);

    void updateMenuCategory(MenuCategoryUpdateRequest request, @MappingTarget MenuCategory menuCategory);


}