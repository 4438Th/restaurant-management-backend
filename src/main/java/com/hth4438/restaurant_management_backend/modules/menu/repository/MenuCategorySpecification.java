package com.hth4438.restaurant_management_backend.modules.menu.repository;

import com.hth4438.restaurant_management_backend.modules.menu.entity.MenuCategory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class MenuCategorySpecification {
    public static Specification<MenuCategory> hasStatus(String status) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(status)) return null;
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }
    public static Specification<MenuCategory> hasSearchText(String search) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(search)) return null;
            String likePattern = "%" + search.toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("categoryName")), likePattern)
            );
        };
    }
}
