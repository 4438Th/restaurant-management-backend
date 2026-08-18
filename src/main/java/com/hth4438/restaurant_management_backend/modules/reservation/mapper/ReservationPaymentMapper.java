package com.hth4438.restaurant_management_backend.modules.reservation.mapper;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import com.hth4438.restaurant_management_backend.modules.payment.event.InvoiceCreateEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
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
}