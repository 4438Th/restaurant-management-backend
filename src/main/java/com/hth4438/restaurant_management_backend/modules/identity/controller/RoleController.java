package com.hth4438.restaurant_management_backend.modules.identity.controller;

import com.hth4438.restaurant_management_backend.common.dto.request.OffsetPageRequest;
import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.PageResponse;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.RoleCreateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.response.RoleResponse;
import com.hth4438.restaurant_management_backend.modules.identity.service.RoleService;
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
    ApiResponse<OffsetPageResponse<RoleResponse>> getAll(OffsetPageRequest request) {
        return ApiResponse.<OffsetPageResponse<RoleResponse>>builder()
                .result(roleService.getAll(request))
                .build();
    }

}
