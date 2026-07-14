package com.hth4438.restaurant_management_backend.modules.identity.controller;

import com.hth4438.restaurant_management_backend.common.dto.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.UserCreateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.UserUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.response.UserResponse;
import com.hth4438.restaurant_management_backend.modules.identity.service.UserService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/users")
public class UserController {
    UserService userService;

    @PostMapping
    ApiResponse<UserResponse> create(@Valid @RequestBody UserCreateRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.create(request))
                .build();
    }

    @GetMapping
    ApiResponse<OffsetPageResponse<UserResponse>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "role", required = false) String role
    ) {
        return ApiResponse.<OffsetPageResponse<UserResponse>>builder()
                .result(userService.getAll(page, size, search, status, role))
                .build();
    }


    @PatchMapping("/{id}")
    ApiResponse<UserResponse> update(@PathVariable String id, @Valid @RequestBody UserUpdateRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.update(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    ApiResponse<String> delete(@PathVariable String id) {
        userService.delete(id);
        return ApiResponse.<String>builder()
                .result("User has been deleted")
                .build();
    }

    @PostMapping("/{id}/restore")
    ApiResponse<String> restore(@PathVariable String id) {
        userService.restore(id);
        return ApiResponse.<String>builder()
                .result("User has been restored")
                .build();
    }

    @GetMapping("/trash")
    public ApiResponse<OffsetPageResponse<UserResponse>> getTrash(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search
    ) {
        return ApiResponse.<OffsetPageResponse<UserResponse>>builder()
                .result(userService.getTrash(page, size, search))
                .build();
    }
}
