package com.hth4438.restaurant_management_backend.modules.reservation.mapper;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import com.hth4438.restaurant_management_backend.modules.payment.event.InvoiceCreateEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.reservation.event.CreateReservationEventCommand;
import com.hth4438.restaurant_management_backend.modules.reservation.event.ReservationCreatedEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        imports = {InvoiceType.class},
        unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE
)
public interface ReservationPaymentMapper {

    @Mapping(target = "targetType", expression = "java(InvoiceType.RESERVATION_DEPOSIT)")
    @Mapping(target = "targetId", source = "id")
    @Mapping(target = "customerName", source = "customerName")
    @Mapping(target = "customerPhone", source = "customerPhone")
    @Mapping(target = "subTotal", source = "depositAmount")
    @Mapping(target = "discountAmount", expression = "java(java.math.BigDecimal.ZERO)")
    @Mapping(target = "taxAmount", expression = "java(java.math.BigDecimal.ZERO)")
    @Mapping(target = "note", ignore = true)
    InvoiceCreateEvent toInvoiceCreateEvent(TableReservation reservation);

    @Mapping(target = "reservation.id", source = "reservation.id")
    @Mapping(target = "reservation.tableId", source = "reservation.table.id")
    @Mapping(target = "reservation.customerName", source = "reservation.customerName")
    @Mapping(target = "reservation.customerPhone", source = "reservation.customerPhone")
    @Mapping(target = "reservation.depositAmount", source = "reservation.depositAmount")
    @Mapping(target = "preOrderItems", source = "preOrderPayloads")
    ReservationCreatedEvent toReservationCreatedEvent(CreateReservationEventCommand command);
}