package com.hth4438.restaurant_management_backend.modules.order.repository;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderStatus;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

public class OrderSpecification {

    public static Specification<Order> hasSearchText(String search) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(search)) {
                return cb.conjunction();
            }

            String likePattern = "%" + search.trim().toLowerCase() + "%";
            Join<Order, Table> tableJoin = root.join("table", JoinType.LEFT);

            return cb.or(
                    cb.like(cb.lower(root.get("customerName")), likePattern),
                    cb.like(cb.lower(root.get("customerPhone")), likePattern),
                    cb.like(cb.lower(root.get("id")), likePattern),
                    cb.like(cb.lower(tableJoin.get("tableName")), likePattern) // Điều chỉnh đúng tên field trong Table entity (tableName/name)
            );
        };
    }

    public static Specification<Order> hasStatus(OrderStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<Order> hasTableId(String tableId) {
        return (root, query, cb) -> !StringUtils.hasText(tableId)
                ? cb.conjunction()
                : cb.equal(root.get("table").get("id"), tableId);
    }

    public static Specification<Order> hasReservationId(String reservationId) {
        return (root, query, cb) -> !StringUtils.hasText(reservationId)
                ? cb.conjunction()
                : cb.equal(root.get("reservation").get("id"), reservationId);
    }

    public static Specification<Order> hasCustomerName(String customerName) {
        return (root, query, cb) -> !StringUtils.hasText(customerName)
                ? cb.conjunction()
                : cb.like(cb.lower(root.get("customerName")), "%" + customerName.trim().toLowerCase() + "%");
    }

    public static Specification<Order> hasCustomerPhone(String customerPhone) {
        return (root, query, cb) -> !StringUtils.hasText(customerPhone)
                ? cb.conjunction()
                : cb.like(cb.lower(root.get("customerPhone")), "%" + customerPhone.trim() + "%");
    }

    public static Specification<Order> createdBetween(LocalDateTime fromDate, LocalDateTime toDate) {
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