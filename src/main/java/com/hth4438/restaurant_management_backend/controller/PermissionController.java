package com.hth4438.restaurant_management_backend.controller;

import com.hth4438.restaurant_management_backend.dto.request.PermissionCreateRequest;
import com.hth4438.restaurant_management_backend.dto.base.ApiResponse;
import com.hth4438.restaurant_management_backend.dto.base.PageResponse;
import com.hth4438.restaurant_management_backend.dto.response.PermissionResponse;
import com.hth4438.restaurant_management_backend.service.PermissionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/permissions")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionController {
    PermissionService permissionService;

    @PostMapping
    ApiResponse<PermissionResponse> create(@RequestBody PermissionCreateRequest request) {
        return ApiResponse.<PermissionResponse>builder()
                .result(permissionService.create(request))
                .build();
    }

    @GetMapping
    ApiResponse<PageResponse<PermissionResponse>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.<PageResponse<PermissionResponse>>builder()
                .result(permissionService.getAll(page, size))
                .build();
    }

    @GetMapping("/{name}")
    ApiResponse<PermissionResponse> getById(@PathVariable String name) {
        return ApiResponse.<PermissionResponse>builder()
                .result(permissionService.getPermission(name))
                .build();
    }
}
