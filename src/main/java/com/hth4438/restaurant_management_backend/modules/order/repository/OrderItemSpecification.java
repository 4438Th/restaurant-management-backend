package com.hth4438.restaurant_management_backend.modules.order.repository;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderItemStatus;
import com.hth4438.restaurant_management_backend.modules.menu.entity.Dish;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import com.hth4438.restaurant_management_backend.modules.order.entity.OrderItem;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collection;

public class OrderItemSpecification {

    public static Specification<OrderItem> hasStatus(OrderItemStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<OrderItem> hasStatusIn(Collection<OrderItemStatus> statuses) {
        return (root, query, cb) -> (statuses == null || statuses.isEmpty())
                ? cb.conjunction()
                : root.get("status").in(statuses);
    }

    public static Specification<OrderItem> hasTableId(String tableId) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(tableId)) return cb.conjunction();
            Join<OrderItem, Order> orderJoin = root.join("order", JoinType.INNER);
            return cb.equal(orderJoin.get("table").get("id"), tableId);
        };
    }

    public static Specification<OrderItem> hasOrderId(String orderId) {
        return (root, query, cb) -> !StringUtils.hasText(orderId)
                ? cb.conjunction()
                : cb.equal(root.get("order").get("id"), orderId);
    }

    public static Specification<OrderItem> hasSearchText(String search) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(search)) return cb.conjunction();
            String pattern = "%" + search.trim().toLowerCase() + "%";
            Join<OrderItem, Dish> dishJoin = root.join("dish", JoinType.LEFT);

            return cb.or(
                    cb.like(cb.lower(dishJoin.get("name")), pattern),
                    cb.like(cb.lower(root.get("note")), pattern)
            );
        };
    }

    public static Specification<OrderItem> createdBetween(LocalDateTime fromDate, LocalDateTime toDate) {
        return (root, query, cb) -> {
            if (fromDate == null && toDate == null) return cb.conjunction();
            if (fromDate != null && toDate != null) return cb.between(root.get("createdAt"), fromDate, toDate);
            if (fromDate != null) return cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate);
            return cb.lessThanOrEqualTo(root.get("createdAt"), toDate);
        };
    }
}