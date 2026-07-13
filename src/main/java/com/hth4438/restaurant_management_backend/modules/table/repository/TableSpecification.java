package com.hth4438.restaurant_management_backend.modules.table.repository;

import com.hth4438.restaurant_management_backend.common.constant.business.TableArea;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableType;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class TableSpecification {
    public static Specification<Table> hasSearchText(String search) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(search)) return null;
            String likePattern = "%" + search.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("tableName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("area").as(String.class)), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("type").as(String.class)), likePattern)
            );
        };
    }

    public static Specification<Table> hasStatus(String status) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(status) || "All".equalsIgnoreCase(status)) return null;
            try {
                TableStatus enumStatus = TableStatus.valueOf(status.toUpperCase().trim());
                return criteriaBuilder.equal(root.get("status"), enumStatus);
            } catch (IllegalArgumentException e) {
                return null;
            }
        };
    }

    public static Specification<Table> hasType(String type) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(type) || "All".equalsIgnoreCase(type)) return null;
            try {
                TableType enumType = TableType.valueOf(type.toUpperCase().trim());
                return criteriaBuilder.equal(root.get("type"), enumType);
            } catch (IllegalArgumentException e) {
                return null;
            }
        };
    }

    public static Specification<Table> hasArea(String area) {
        return (root, query, criteriaBuilder) -> {
            if (!StringUtils.hasText(area) || "All".equalsIgnoreCase(area)) return null;
            try {
                TableArea enumArea = TableArea.valueOf(area.toUpperCase().trim());
                return criteriaBuilder.equal(root.get("area"), enumArea);
            } catch (IllegalArgumentException e) {
                return null;
            }
        };
    }
}