package com.hth4438.restaurant_management_backend.modules.payment.strategy.impl;

import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.PaymentTransactionCreateRequest;
import com.hth4438.restaurant_management_backend.modules.payment.entity.Invoice;
import com.hth4438.restaurant_management_backend.modules.payment.entity.PaymentTransaction;
import com.hth4438.restaurant_management_backend.modules.payment.strategy.PaymentStrategy;
import org.springframework.stereotype.Component;

@Component
public class CashPaymentStrategy implements PaymentStrategy {
    @Override
    public PaymentMethod getPaymentMethod() {
        return PaymentMethod.CASH;
    }

    @Override
    public void process(PaymentTransaction transaction, Invoice invoice, PaymentTransactionCreateRequest request) {
        transaction.markSuccess();
    }
}
