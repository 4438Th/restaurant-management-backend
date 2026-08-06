package com.hth4438.restaurant_management_backend.modules.order.repository;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderItemStatus;
import com.hth4438.restaurant_management_backend.modules.menu.entity.Dish;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import com.hth4438.restaurant_management_backend.modules.order.entity.OrderItem;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class OrderItemSpecification {

    public static Specification<OrderItem> hasStatus(OrderItemStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) return null;
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public static Specification<OrderItem> hasOrderId(String orderId) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(orderId)) return null;
            return criteriaBuilder.equal(root.get("order").get("id"), orderId);
        };
    }

    public static Specification<OrderItem> hasSearchText(String search) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(search)) return null;
            String likePattern = "%" + search.trim().toLowerCase() + "%";

            // Join sang Dish để tìm món theo tên món ăn
            Join<OrderItem, Dish> dishJoin = root.join("dish", JoinType.LEFT);
            // Join sang Order để tìm theo ghi chú hoặc thông tin đơn
            Join<OrderItem, Order> orderJoin = root.join("order", JoinType.LEFT);

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(dishJoin.get("name")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("note")), likePattern)
            );
        };
    }
}