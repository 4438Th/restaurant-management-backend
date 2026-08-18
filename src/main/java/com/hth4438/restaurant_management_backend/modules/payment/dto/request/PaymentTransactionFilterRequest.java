package com.hth4438.restaurant_management_backend.modules.payment.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
import com.hth4438.restaurant_management_backend.common.constant.business.TransactionStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TransactionType;
import com.hth4438.restaurant_management_backend.common.dto.request.OffsetPageRequest;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;

@Data
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentTransactionFilterRequest extends OffsetPageRequest {

    String search;
    String invoiceId;
    TransactionStatus status;
    TransactionType type;
    PaymentMethod paymentMethod;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    Instant fromDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    Instant toDate;
}