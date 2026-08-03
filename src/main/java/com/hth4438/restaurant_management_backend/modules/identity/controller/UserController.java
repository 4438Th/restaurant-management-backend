package com.hth4438.restaurant_management_backend.modules.identity.controller;

import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.UserCreateRequest;
import com.hth4438.restaurant_management_backend.modules.identity.dto.request.UserFilterRequest;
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
    public ApiResponse<UserResponse> create(@Valid @RequestBody UserCreateRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.create(request))
                .build();
    }

    @GetMapping
    public ApiResponse<OffsetPageResponse<UserResponse>> getAll(@Valid @ModelAttribute UserFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<UserResponse>>builder()
                .result(userService.getAll(request))
                .build();
    }

    @GetMapping("/trash")
    public ApiResponse<OffsetPageResponse<UserResponse>> getTrash(@Valid @ModelAttribute UserFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<UserResponse>>builder()
                .result(userService.getTrash(request))
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<UserResponse> update(@PathVariable String id, @Valid @RequestBody UserUpdateRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.update(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable String id) {
        userService.delete(id);
        return ApiResponse.<String>builder()
                .result("User has been deleted!")
                .build();
    }

    @PostMapping("/{id}/restore")
    public ApiResponse<String> restore(@PathVariable String id) {
        userService.restore(id);
        return ApiResponse.<String>builder()
                .result("User has been restored!")
                .build();
    }

}
