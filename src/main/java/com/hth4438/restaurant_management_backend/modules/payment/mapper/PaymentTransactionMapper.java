package com.hth4438.restaurant_management_backend.modules.payment.mapper;

import com.hth4438.restaurant_management_backend.modules.payment.dto.request.PaymentTransactionCreateRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.response.PaymentTransactionResponse;
import com.hth4438.restaurant_management_backend.modules.payment.entity.PaymentTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface PaymentTransactionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "transactionCode", ignore = true)
    @Mapping(target = "invoice", ignore = true)
    @Mapping(target = "status", ignore = true)
    PaymentTransaction toPaymentTransaction(PaymentTransactionCreateRequest request);

    @Mapping(target = "invoiceId", source = "invoice.id")
    PaymentTransactionResponse toPaymentTransactionResponse(PaymentTransaction paymentTransaction);

}