package com.hth4438.restaurant_management_backend.modules.menu.controller;

import com.hth4438.restaurant_management_backend.common.dto.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.PageResponse;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuItemCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuItemUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.MenuItemResponse;
import com.hth4438.restaurant_management_backend.modules.menu.service.MenuItemService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/menu-items")
public class MenuItemController {
    MenuItemService menuItemService;

    @PostMapping
    ApiResponse<MenuItemResponse> create(@RequestBody MenuItemCreateRequest request) {
        return ApiResponse.<MenuItemResponse>builder()
                .result(menuItemService.create(request))
                .build();
    }

    @GetMapping
    ApiResponse<PageResponse<MenuItemResponse>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status
    ) {
        return ApiResponse.<PageResponse<MenuItemResponse>>builder()
                .result(menuItemService.getAll(page, size, search, status))
                .build();
    }

    @PatchMapping("/{id}")
    ApiResponse<MenuItemResponse> update(@PathVariable String id, @Valid @RequestBody MenuItemUpdateRequest request) {
        return ApiResponse.<MenuItemResponse>builder()
                .result(menuItemService.update(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    ApiResponse<String> delete(@PathVariable String id) {
        menuItemService.delete(id);
        return ApiResponse.<String>builder()
                .result("Menu item has been deleted")
                .build();
    }

    @PostMapping("/{id}/restore")
    ApiResponse<String> restore(@PathVariable String id) {
        menuItemService.restore(id);
        return ApiResponse.<String>builder()
                .result("Menu item has been restored")
                .build();
    }

    @GetMapping("/trash")
    public ApiResponse<PageResponse<MenuItemResponse>> getTrash(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search
    ) {
        return ApiResponse.<PageResponse<MenuItemResponse>>builder()
                .result(menuItemService.getTrash(page, size, search))
                .build();
    }
}
