package com.hth4438.restaurant_management_backend.controller;

import com.hth4438.restaurant_management_backend.dto.base.ApiResponse;
import com.hth4438.restaurant_management_backend.dto.base.PageResponse;
import com.hth4438.restaurant_management_backend.dto.request.AssignPermissionsRequest;
import com.hth4438.restaurant_management_backend.dto.request.RemovePermissionsRequest;
import com.hth4438.restaurant_management_backend.dto.request.RoleCreateRequest;
import com.hth4438.restaurant_management_backend.dto.response.RoleResponse;
import com.hth4438.restaurant_management_backend.service.RoleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleController {
    RoleService roleService;

    @PostMapping
    ApiResponse<RoleResponse> create(@RequestBody RoleCreateRequest request) {
        return ApiResponse.<RoleResponse>builder()
                .result(roleService.create(request))
                .build();
    }

    @GetMapping
    ApiResponse<PageResponse<RoleResponse>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.<PageResponse<RoleResponse>>builder()
                .result(roleService.getAll(page, size))
                .build();
    }

    @GetMapping("/{name}")
    ApiResponse<RoleResponse> getById(@PathVariable String name) {
        return ApiResponse.<RoleResponse>builder()
                .result(roleService.getRole(name))
                .build();
    }

    @PostMapping("/assign-permissions")
    ApiResponse<RoleResponse> assignPermissions(@RequestBody AssignPermissionsRequest request) {
        return ApiResponse.<RoleResponse>builder()
                .result(roleService.assignPermissions(request))
                .build();
    }

    @PostMapping("/remove-permissions")
    ApiResponse<RoleResponse> removePermissions(@RequestBody RemovePermissionsRequest request) {
        return ApiResponse.<RoleResponse>builder()
                .result(roleService.removePermissions(request))
                .build();
    }
}
