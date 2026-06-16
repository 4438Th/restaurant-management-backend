package com.hth4438.restaurant_management_backend.repository.specification;

import com.hth4438.restaurant_management_backend.entity.User;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class UserSpecification {
    public static Specification<User> hasStatus(String status) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(status)) return null;
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }
    public static Specification<User> hasSearchText(String search) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(search)) return null;
            String likePattern = "%" + search.toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("username")), likePattern)
            );
        };
    }
}
