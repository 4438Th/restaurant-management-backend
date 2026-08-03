package com.hth4438.restaurant_management_backend.modules.identity.controller;

import com.hth4438.restaurant_management_backend.common.dto.request.OffsetPageRequest;
import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.PermissionCreateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.response.PermissionResponse;
import com.hth4438.restaurant_management_backend.modules.identity.service.PermissionService;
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
    ApiResponse<OffsetPageResponse<PermissionResponse>> getAll(OffsetPageRequest request) {
        return ApiResponse.<OffsetPageResponse<PermissionResponse>>builder()
                .result(permissionService.getAll(request))
                .build();
    }

    @GetMapping("/{name}")
    ApiResponse<PermissionResponse> getById(@PathVariable String name) {
        return ApiResponse.<PermissionResponse>builder()
                .result(permissionService.getPermission(name))
                .build();
    }
}
