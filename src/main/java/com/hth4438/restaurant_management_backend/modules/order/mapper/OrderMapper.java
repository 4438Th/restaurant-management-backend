package com.hth4438.restaurant_management_backend.modules.order.mapper;

import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderCreateRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.order.dto.response.OrderResponse;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        uses = {OrderItemMapper.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "table", ignore = true)
    @Mapping(target = "reservation", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "cancelReason", ignore = true)
    @Mapping(target = "items", ignore = true)
    Order toOrder(OrderCreateRequest request);

    @Mapping(target = "tableId", source = "table.id")
    @Mapping(target = "tableName", source = "table.tableName")
    @Mapping(target = "reservationId", source = "reservation.id")
    OrderResponse toOrderResponse(Order order);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "table", ignore = true)
    @Mapping(target = "reservation", ignore = true)
    @Mapping(target = "items", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateOrder(OrderUpdateRequest request, @MappingTarget Order order);
}