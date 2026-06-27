package com.hth4438.restaurant_management_backend.modules.menu.mapper;

import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuItemCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuItemUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.MenuItemResponse;
import com.hth4438.restaurant_management_backend.modules.menu.entity.MenuItem;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MenuItemMapper {
    MenuItem toMenuItem(MenuItemCreateRequest request);

    MenuItemResponse toMenuItemResponse(MenuItem menuItem);

    void updateMenuItem(MenuItemUpdateRequest request, @MappingTarget MenuItem menuItem);

}