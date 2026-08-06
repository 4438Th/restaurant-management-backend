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

    public static Specification<Order> hasStatus(OrderStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) return null;
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public static Specification<Order> hasSearchText(String search) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(search)) return null;
            String likePattern = "%" + search.trim().toLowerCase() + "%";

            Join<Order, Table> tableJoin = root.join("table", JoinType.LEFT);

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("customerName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("customerPhone")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(tableJoin.get("name")), likePattern)
            );
        };
    }

    public static Specification<Order> createdBetween(LocalDateTime fromDate, LocalDateTime toDate) {
        return (root, query, criteriaBuilder) -> {
            if (fromDate == null && toDate == null) return null;
            if (fromDate != null && toDate != null) {
                return criteriaBuilder.between(root.get("createdAt"), fromDate, toDate);
            }
            if (fromDate != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), fromDate);
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), toDate);
        };
    }
}