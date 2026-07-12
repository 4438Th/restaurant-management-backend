package com.hth4438.restaurant_management_backend.modules.identity.repository;

import com.hth4438.restaurant_management_backend.modules.identity.entity.Role;
import com.hth4438.restaurant_management_backend.modules.identity.entity.User;
import jakarta.persistence.criteria.Join;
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

    public static Specification<User> hasRole(String roleName) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(roleName)) return null;
            Join<User, Role> userRoleJoin = root.join("roles");
            return criteriaBuilder.equal(userRoleJoin.get("name"), roleName);
        };
    }
}
