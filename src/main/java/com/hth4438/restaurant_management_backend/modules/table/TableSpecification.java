package com.hth4438.restaurant_management_backend.modules.table;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class TableSpecification {
    public static Specification<Table> hasStatus(String status) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(status)) return null;
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public static Specification<Table> hasSearchText(String search) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(search)) return null;
            String likePattern = "%" + search.toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("tableName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("area")), likePattern)
            );
        };
    }
}
