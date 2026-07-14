package com.hth4438.restaurant_management_backend.modules.menu.controller;

import com.hth4438.restaurant_management_backend.common.dto.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuCategoryCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuCategoryUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.MenuCategoryAnalyticsResponse;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.MenuCategoryResponse;
import com.hth4438.restaurant_management_backend.modules.menu.service.MenuCategoryService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/menu/categories")
public class MenuCategoryController {
    MenuCategoryService menuCategoryService;

    @PostMapping
    ApiResponse<MenuCategoryResponse> create(@Valid @RequestBody MenuCategoryCreateRequest request) {
        return ApiResponse.<MenuCategoryResponse>builder()
                .result(menuCategoryService.create(request))
                .build();
    }

    @GetMapping
    ApiResponse<OffsetPageResponse<MenuCategoryResponse>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status
    ) {
        return ApiResponse.<OffsetPageResponse<MenuCategoryResponse>>builder()
                .result(menuCategoryService.getAll(page, size, search, status))
                .build();
    }

    @PatchMapping("/{id}")
    ApiResponse<MenuCategoryResponse> update(@PathVariable String id, @Valid @RequestBody MenuCategoryUpdateRequest request) {
        return ApiResponse.<MenuCategoryResponse>builder()
                .result(menuCategoryService.update(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    ApiResponse<String> delete(@PathVariable String id) {
        menuCategoryService.delete(id);
        return ApiResponse.<String>builder()
                .result("Menu category has been deleted")
                .build();
    }

    @PostMapping("/{id}/restore")
    ApiResponse<String> restore(@PathVariable String id) {
        menuCategoryService.restore(id);
        return ApiResponse.<String>builder()
                .result("Menu category has been restored")
                .build();
    }

    @GetMapping("/trash")
    public ApiResponse<OffsetPageResponse<MenuCategoryResponse>> getTrash(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search
    ) {
        return ApiResponse.<OffsetPageResponse<MenuCategoryResponse>>builder()
                .result(menuCategoryService.getTrash(page, size, search))
                .build();
    }

    @GetMapping("/analytics")
    public ApiResponse<List<MenuCategoryAnalyticsResponse>> getAnalytics() {
        return ApiResponse.<List<MenuCategoryAnalyticsResponse>>builder()
                .result(menuCategoryService.getAnalytics())
                .build();
    }
}
