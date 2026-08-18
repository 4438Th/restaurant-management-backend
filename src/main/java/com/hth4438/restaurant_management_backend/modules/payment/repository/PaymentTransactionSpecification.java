package com.hth4438.restaurant_management_backend.modules.payment.repository;

import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
import com.hth4438.restaurant_management_backend.common.constant.business.TransactionStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TransactionType;
import com.hth4438.restaurant_management_backend.modules.payment.entity.PaymentTransaction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.Instant;

public class PaymentTransactionSpecification {

    public static Specification<PaymentTransaction> hasSearchText(String search) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(search)) {
                return cb.conjunction();
            }

            String likePattern = "%" + search.trim().toLowerCase() + "%";

            return cb.or(
                    cb.like(cb.lower(root.get("transactionCode")), likePattern),
                    cb.like(cb.lower(root.get("externalRefNo")), likePattern),
                    cb.like(cb.lower(root.get("cashierId")), likePattern),
                    cb.like(cb.lower(root.get("id")), likePattern)
            );
        };
    }

    public static Specification<PaymentTransaction> hasInvoiceId(String invoiceId) {
        return (root, query, cb) -> !StringUtils.hasText(invoiceId)
                ? cb.conjunction()
                : cb.equal(root.get("invoice").get("id"), invoiceId);
    }

    public static Specification<PaymentTransaction> hasStatus(TransactionStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<PaymentTransaction> hasType(TransactionType type) {
        return (root, query, cb) -> type == null ? cb.conjunction() : cb.equal(root.get("type"), type);
    }

    public static Specification<PaymentTransaction> hasPaymentMethod(PaymentMethod paymentMethod) {
        return (root, query, cb) -> paymentMethod == null ? cb.conjunction() : cb.equal(root.get("paymentMethod"), paymentMethod);
    }

    public static Specification<PaymentTransaction> createdBetween(Instant fromDate, Instant toDate) {
        return (root, query, cb) -> {
            if (fromDate == null && toDate == null) {
                return cb.conjunction();
            }
            if (fromDate != null && toDate != null) {
                return cb.between(root.get("createdAt"), fromDate, toDate);
            }
            if (fromDate != null) {
                return cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate);
            }
            return cb.lessThanOrEqualTo(root.get("createdAt"), toDate);
        };
    }
}