package com.hth4438.restaurant_management_backend.controller;

import com.hth4438.restaurant_management_backend.dto.base.ApiResponse;
import com.hth4438.restaurant_management_backend.dto.base.PageResponse;
import com.hth4438.restaurant_management_backend.dto.request.AssignRolesRequest;
import com.hth4438.restaurant_management_backend.dto.request.RemoveRolesRequest;
import com.hth4438.restaurant_management_backend.dto.request.UserCreateRequest;
import com.hth4438.restaurant_management_backend.dto.request.UserUpdateRequest;
import com.hth4438.restaurant_management_backend.dto.response.UserResponse;
import com.hth4438.restaurant_management_backend.service.UserService;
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
    ApiResponse<UserResponse> create(@RequestBody UserCreateRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.create(request))
                .build();
    }

    @GetMapping
    ApiResponse<PageResponse<UserResponse>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status
    ) {
        return ApiResponse.<PageResponse<UserResponse>>builder()
                .result(userService.getAll(page, size, search, status))
                .build();
    }


    @PatchMapping("/{id}")
    ApiResponse<UserResponse> update(@PathVariable String id, @RequestBody UserUpdateRequest request) {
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

    @PostMapping("/{id}")
    ApiResponse<String> restore(@PathVariable String id) {
        userService.restore(id);
        return ApiResponse.<String>builder()
                .result("User has been restored")
                .build();
    }

    @GetMapping("/trash")
    public ApiResponse<PageResponse<UserResponse>> getTrash(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search
    ) {
        return ApiResponse.<PageResponse<UserResponse>>builder()
                .result(userService.getTrash(page, size, search))
                .build();
    }

    @PatchMapping("/{id}/activate")
    ApiResponse<UserResponse> activate(@PathVariable String id) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.activate(id))
                .build();
    }

    @PatchMapping("/{id}/block")
    ApiResponse<UserResponse> block(@PathVariable String id) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.block(id))
                .build();
    }

    @PostMapping("/assign-roles")
    ApiResponse<UserResponse> assignRoles(@RequestBody AssignRolesRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.assignRoles(request))
                .build();
    }

    @PostMapping("/remove-roles")
    ApiResponse<UserResponse> removeRoles(@RequestBody RemoveRolesRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.removeRoles(request))
                .build();
    }
}
