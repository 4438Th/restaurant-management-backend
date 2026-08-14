package com.hth4438.restaurant_management_backend.modules.reservation.mapper;

import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationCreateRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.response.PreOrderItemResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.response.TableReservationResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TableReservationMapper {

    @Mapping(target = "table", ignore = true)
    @Mapping(target = "status", ignore = true)
    TableReservation toTableReservation(TableReservationCreateRequest request);

    @Mapping(target = "tableId", source = "table.id")
    @Mapping(target = "tableName", source = "table.tableName")
    @Mapping(target = "tableArea", source = "table.area")
    @Mapping(target = "preOrderId", source = "preOrder.id")
    @Mapping(target = "preOrderItems", source = "preOrder", qualifiedByName = "mapPreOrderItems")
    TableReservationResponse toTableReservationResponse(TableReservation reservation);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "table", ignore = true)
    void updateTableReservation(TableReservationUpdateRequest request, @MappingTarget TableReservation reservation);

    @Named("mapPreOrderItems")
    default List<PreOrderItemResponse> mapPreOrderItems(Order preOrder) {
        if (preOrder == null || preOrder.getItems() == null) {
            return List.of();
        }

        return preOrder.getItems().stream()
                .map(item -> PreOrderItemResponse.builder()
                        .dishId(item.getDish() != null ? item.getDish().getId() : null)
                        .dishName(item.getDish() != null ? item.getDish().getDishName() : null)
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .note(item.getNote())
                        .build())
                .toList();
    }
}