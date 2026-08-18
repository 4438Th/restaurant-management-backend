package com.hth4438.restaurant_management_backend.modules.payment.strategy;

import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.PaymentTransactionCreateRequest;
import com.hth4438.restaurant_management_backend.modules.payment.entity.Invoice;
import com.hth4438.restaurant_management_backend.modules.payment.entity.PaymentTransaction;

public interface PaymentStrategy {
    PaymentMethod getPaymentMethod();

    void process(PaymentTransaction transaction, Invoice invoice, PaymentTransactionCreateRequest request);
}
