package com.hth4438.restaurant_management_backend.modules.order.mapper;

import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderItemCreateRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderItemUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.response.OrderItemResponse;
import com.hth4438.restaurant_management_backend.modules.order.entity.OrderItem;
import org.mapstruct.*;

import java.math.BigDecimal;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderItemMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "dish", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "cancelReason", ignore = true)
    OrderItem toOrderItem(OrderItemCreateRequest request);

    @Mapping(target = "orderId", source = "order.id")
    @Mapping(target = "dishId", source = "dish.id")
    @Mapping(target = "dishName", source = "dish.dishName")
    @Mapping(target = "dishImage", source = "dish.imageUrl")
    @Mapping(target = "totalPrice", expression = "java(calculateTotalPrice(orderItem))")
    OrderItemResponse toOrderItemResponse(OrderItem orderItem);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "dish", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateOrderItem(OrderItemUpdateRequest request, @MappingTarget OrderItem orderItem);

    default BigDecimal calculateTotalPrice(OrderItem item) {
        if (item == null || item.getPrice() == null || item.getQuantity() == null) {
            return BigDecimal.ZERO;
        }
        return item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
    }
}