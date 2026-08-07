package com.hth4438.restaurant_management_backend.modules.order.controller;

import com.hth4438.restaurant_management_backend.common.dto.response.ApiResponse;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.KitchenItemFilterRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderItemCreateRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderItemStatusUpdateRequest;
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
@RequestMapping("/orders")
public class OrderItemController {

    OrderItemService orderItemService;


    @PostMapping("/{orderId}/items")
    public ApiResponse<List<OrderItemResponse>> addItemsToOrder(
            @PathVariable String orderId,
            @Valid @RequestBody List<OrderItemCreateRequest> requests) {
        return ApiResponse.<List<OrderItemResponse>>builder()
                .result(orderItemService.createBatch(orderId, requests))
                .build();
    }


    @GetMapping("/items/kitchen")
    public ApiResponse<OffsetPageResponse<OrderItemResponse>> getKitchenItems(@Valid @ModelAttribute KitchenItemFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<OrderItemResponse>>builder()
                .result(orderItemService.getKitchenItems(request))
                .build();
    }


    @PutMapping("/items/{itemId}")
    public ApiResponse<OrderItemResponse> updateItem(
            @PathVariable String itemId,
            @Valid @RequestBody OrderItemUpdateRequest request) {
        return ApiResponse.<OrderItemResponse>builder()
                .result(orderItemService.updateItem(itemId, request))
                .build();
    }


    @PatchMapping("/items/{itemId}/status")
    public ApiResponse<OrderItemResponse> updateStatus(
            @PathVariable String itemId,
            @Valid @RequestBody OrderItemStatusUpdateRequest request) {
        return ApiResponse.<OrderItemResponse>builder()
                .result(orderItemService.updateStatus(itemId, request.getStatus()))
                .build();
    }

    @DeleteMapping("/items/{itemId}")
    public ApiResponse<Void> removeItem(@PathVariable String itemId) {
        orderItemService.removeItem(itemId);
        return ApiResponse.<Void>builder()
                .message("Item removed from order successfully")
                .build();
    }
}