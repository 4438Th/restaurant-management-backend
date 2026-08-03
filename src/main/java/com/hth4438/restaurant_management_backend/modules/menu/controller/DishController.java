package com.hth4438.restaurant_management_backend.modules.menu.controller;

import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishCreateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishFilterRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.request.DishUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.DishAnalyticsResponse;
import com.hth4438.restaurant_management_backend.modules.menu.dto.response.DishResponse;
import com.hth4438.restaurant_management_backend.modules.menu.service.DishService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/menu/dishes")
public class DishController {
    DishService dishService;

    @PostMapping
    ApiResponse<DishResponse> create(@Valid @RequestBody DishCreateRequest request) {
        return ApiResponse.<DishResponse>builder()
                .result(dishService.create(request))
                .build();
    }

    @GetMapping
    ApiResponse<OffsetPageResponse<DishResponse>> getAll(@Valid @ModelAttribute DishFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<DishResponse>>builder()
                .result(dishService.getAll(request))
                .build();
    }

    @GetMapping("/trash")
    public ApiResponse<OffsetPageResponse<DishResponse>> getTrash(@Valid @ModelAttribute DishFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<DishResponse>>builder()
                .result(dishService.getTrash(request))
                .build();
    }

    @GetMapping("/analytics")
    public ApiResponse<DishAnalyticsResponse> getAnalytics() {
        return ApiResponse.<DishAnalyticsResponse>builder()
                .result(dishService.getAnalytics())
                .build();
    }

    @PatchMapping("/{id}")
    ApiResponse<DishResponse> update(@PathVariable String id, @Valid @RequestBody DishUpdateRequest request) {
        return ApiResponse.<DishResponse>builder()
                .result(dishService.update(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    ApiResponse<String> delete(@PathVariable String id) {
        dishService.delete(id);
        return ApiResponse.<String>builder()
                .result("Dish has been deleted")
                .build();
    }

    @PostMapping("/{id}/restore")
    ApiResponse<String> restore(@PathVariable String id) {
        dishService.restore(id);
        return ApiResponse.<String>builder()
                .result("Dish has been restored")
                .build();
    }


}
