package com.hth4438.restaurant_management_backend.modules.payment.mapper;

import com.hth4438.restaurant_management_backend.modules.payment.dto.request.InvoiceCreateRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.response.InvoiceResponse;
import com.hth4438.restaurant_management_backend.modules.payment.entity.Invoice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        uses = {PaymentTransactionMapper.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface InvoiceMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "invoiceCode", ignore = true)
    @Mapping(target = "finalAmount", ignore = true)
    @Mapping(target = "paidAmount", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "transactions", ignore = true)
    Invoice toInvoice(InvoiceCreateRequest request);

    @Mapping(target = "remainingAmount", expression = "java(invoice.getRemainingAmount())")
    InvoiceResponse toInvoiceResponse(Invoice invoice);

}