package com.hth4438.restaurant_management_backend.modules.reservation.repository;

import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class TableReservationSpecification {
    public static Specification<TableReservation> hasStatus(String status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) return null;
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public static Specification<TableReservation> hasSearchText(String search) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(search)) return null;
            String likePattern = "%" + search.toLowerCase() + "%";
            Join<Object, Object> tableJoin = root.join("table");
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("customerName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("customerPhone")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(tableJoin.get("tableName")), likePattern)
            );
        };
    }
}
