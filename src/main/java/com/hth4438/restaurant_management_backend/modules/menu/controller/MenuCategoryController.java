package com.hth4438.restaurant_management_backend.modules.menu.controller;

import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuCategoryCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.MenuCategoryFilterRequest;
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
    public ApiResponse<MenuCategoryResponse> create(@Valid @RequestBody MenuCategoryCreateRequest request) {
        return ApiResponse.<MenuCategoryResponse>builder()
                .result(menuCategoryService.create(request))
                .build();
    }

    @GetMapping
    public ApiResponse<OffsetPageResponse<MenuCategoryResponse>> getAll(@Valid @ModelAttribute MenuCategoryFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<MenuCategoryResponse>>builder()
                .result(menuCategoryService.getAll(request))
                .build();
    }

    @GetMapping("/trash")
    public ApiResponse<OffsetPageResponse<MenuCategoryResponse>> getTrash(@Valid @ModelAttribute MenuCategoryFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<MenuCategoryResponse>>builder()
                .result(menuCategoryService.getTrash(request))
                .build();
    }

    @GetMapping("/analytics")
    public ApiResponse<List<MenuCategoryAnalyticsResponse>> getAnalytics() {
        return ApiResponse.<List<MenuCategoryAnalyticsResponse>>builder()
                .result(menuCategoryService.getAnalytics())
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<MenuCategoryResponse> update(@PathVariable String id, @Valid @RequestBody MenuCategoryUpdateRequest request) {
        return ApiResponse.<MenuCategoryResponse>builder()
                .result(menuCategoryService.update(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable String id) {
        menuCategoryService.delete(id);
        return ApiResponse.<String>builder()
                .result("Menu category has been deleted!")
                .build();
    }

    @PostMapping("/{id}/restore")
    public ApiResponse<String> restore(@PathVariable String id) {
        menuCategoryService.restore(id);
        return ApiResponse.<String>builder()
                .result("Menu category has been restored!")
                .build();
    }


}