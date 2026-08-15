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

    @GetMapping("/items/kitchen")
    public ApiResponse<OffsetPageResponse<OrderItemResponse>> getKitchenItems(
            @Valid @ModelAttribute KitchenItemFilterRequest request) {
        return ApiResponse.<OffsetPageResponse<OrderItemResponse>>builder()
                .result(orderItemService.getKitchenItems(request))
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


}