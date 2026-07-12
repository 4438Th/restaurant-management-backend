package com.hth4438.restaurant_management_backend.modules.menu.repository;

import com.hth4438.restaurant_management_backend.common.constant.business.DishType;
import com.hth4438.restaurant_management_backend.modules.menu.entity.Dish;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class DishSpecification {
    public static Specification<Dish> hasStatus(String status) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(status)) return null;
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public static Specification<Dish> hasSearchText(String search) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(search)) return null;
            String likePattern = "%" + search.toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("dishName")), likePattern)
            );
        };
    }

    public static Specification<Dish> hasType(String type) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(type)) return null;
            try {
                DishType dishType = DishType.valueOf(type.toUpperCase());
                return criteriaBuilder.equal(root.get("type"), dishType);
            } catch (IllegalArgumentException e) {
                return null;
            }
        };
    }

    public static Specification<Dish> hasCategoryId(String categoryId) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(categoryId)) return null;
            return criteriaBuilder.equal(root.get("category").get("id"), categoryId);
        };
    }
}
