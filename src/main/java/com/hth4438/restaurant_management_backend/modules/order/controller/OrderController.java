package com.hth4438.restaurant_management_backend.modules.order.controller;

import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.*;
import com.hth4438.restaurant_management_backend.modules.order.dto.response.OrderResponse;
import com.hth4438.restaurant_management_backend.modules.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/orders")
public class OrderController {

    OrderService orderService;

    @GetMapping
    public ApiResponse<OffsetPageResponse<OrderResponse>> getAll(@Valid @ModelAttribute OrderFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<OrderResponse>>builder()
                .result(orderService.getAll(request))
                .build();
    }

    @PostMapping
    public ApiResponse<OrderResponse> create(@Valid @RequestBody OrderCreateRequest request) {
        return ApiResponse.<OrderResponse>builder()
                .result(orderService.create(request))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> getById(@PathVariable String id) {
        return ApiResponse.<OrderResponse>builder()
                .result(orderService.getById(id))
                .build();
    }


    @PutMapping("/{id}")
    public ApiResponse<OrderResponse> updateOrderInfo(
            @PathVariable String id,
            @Valid @RequestBody OrderUpdateInfoRequest request) {
        return ApiResponse.<OrderResponse>builder()
                .result(orderService.updateOrderInfo(id, request))
                .build();
    }

    @PatchMapping("/{id}/change-table")
    public ApiResponse<OrderResponse> changeTable(
            @PathVariable String id,
            @Valid @RequestBody OrderChangeTableRequest request) {
        return ApiResponse.<OrderResponse>builder()
                .result(orderService.changeTable(id, request))
                .build();
    }

    @PutMapping("/{id}/checkout")
    public ApiResponse<OrderResponse> checkout(@PathVariable String id) {
        return ApiResponse.<OrderResponse>builder()
                .result(orderService.checkout(id))
                .build();
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<Void> cancelOrder(
            @PathVariable String id,
            @Valid @RequestBody OrderCancelRequest request) {
        orderService.cancel(id, request);
        return ApiResponse.<Void>builder()
                .message("Order cancelled successfully")
                .build();
    }
}