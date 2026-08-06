package com.hth4438.restaurant_management_backend.modules.order.controller;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderItemStatus;
import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderItemCreateRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderItemUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.response.OrderItemResponse;
import com.hth4438.restaurant_management_backend.modules.order.service.OrderItemService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/order-items")
public class OrderItemController {

    OrderItemService orderItemService;

    @PostMapping("/order/{orderId}")
    public ApiResponse<List<OrderItemResponse>> addItemsToOrder(
            @PathVariable String orderId,
            @Valid @RequestBody List<OrderItemCreateRequest> requests) {
        return ApiResponse.<List<OrderItemResponse>>builder()
                .result(orderItemService.createBatch(orderId, requests))
                .build();
    }

    @PutMapping("/{itemId}")
    public ApiResponse<OrderItemResponse> updateItem(
            @PathVariable String itemId,
            @Valid @RequestBody OrderItemUpdateRequest request) {
        return ApiResponse.<OrderItemResponse>builder()
                .result(orderItemService.updateItem(itemId, request))
                .build();
    }

    @PatchMapping("/{itemId}/status")
    public ApiResponse<OrderItemResponse> updateStatus(
            @PathVariable String itemId,
            @RequestParam OrderItemStatus status) {
        return ApiResponse.<OrderItemResponse>builder()
                .result(orderItemService.updateStatus(itemId, status))
                .build();
    }

    @DeleteMapping("/{itemId}")
    public ApiResponse<Void> removeItem(@PathVariable String itemId) {
        orderItemService.removeItem(itemId);
        return ApiResponse.<Void>builder()
                .message("Item removed from order successfully")
                .build();
    }
}