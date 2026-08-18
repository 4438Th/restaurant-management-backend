package com.hth4438.restaurant_management_backend.modules.payment.repository;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import com.hth4438.restaurant_management_backend.modules.payment.entity.Invoice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.Instant;

public class InvoiceSpecification {

    public static Specification<Invoice> hasSearchText(String search) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(search)) {
                return cb.conjunction();
            }

            String likePattern = "%" + search.trim().toLowerCase() + "%";

            return cb.or(
                    cb.like(cb.lower(root.get("invoiceCode")), likePattern),
                    cb.like(cb.lower(root.get("customerName")), likePattern),
                    cb.like(cb.lower(root.get("customerPhone")), likePattern),
                    cb.like(cb.lower(root.get("targetId")), likePattern),
                    cb.like(cb.lower(root.get("id").as(String.class)), likePattern)
            );
        };
    }

    public static Specification<Invoice> hasStatus(InvoiceStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<Invoice> hasTargetType(InvoiceType targetType) {
        return (root, query, cb) -> targetType == null ? cb.conjunction() : cb.equal(root.get("targetType"), targetType);
    }

    public static Specification<Invoice> hasTargetId(String targetId) {
        return (root, query, cb) -> !StringUtils.hasText(targetId)
                ? cb.conjunction()
                : cb.equal(root.get("targetId"), targetId);
    }

    public static Specification<Invoice> hasCustomerId(String customerId) {
        return (root, query, cb) -> !StringUtils.hasText(customerId)
                ? cb.conjunction()
                : cb.equal(root.get("customerId"), customerId);
    }

    public static Specification<Invoice> createdBetween(Instant fromDate, Instant toDate) {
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