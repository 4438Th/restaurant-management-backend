package com.hth4438.restaurant_management_backend.modules.reservation.mapper;

import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationCreateRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.response.TableReservationResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TableReservationMapper {

    @Mapping(target = "table", ignore = true)
    @Mapping(target = "status", ignore = true)
    TableReservation toTableReservation(TableReservationCreateRequest request);

    @Mapping(target = "tableId", source = "table.id")
    @Mapping(target = "tableName", source = "table.tableName")
    @Mapping(target = "tableArea", source = "table.area")
    TableReservationResponse toTableReservationResponse(TableReservation reservation);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "table", ignore = true)
    void updateTableReservation(TableReservationUpdateRequest request, @MappingTarget TableReservation reservation);
}