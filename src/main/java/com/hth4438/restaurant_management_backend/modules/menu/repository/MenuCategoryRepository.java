package com.hth4438.restaurant_management_backend.modules.menu.repository;

import com.hth4438.restaurant_management_backend.modules.menu.entity.MenuCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MenuCategoryRepository extends JpaRepository<MenuCategory, String>, JpaSpecificationExecutor<MenuCategory> {

    boolean existsByCategoryName(String categoryName);

    @Query(value = "SELECT * FROM menu_categories WHERE id = :id AND deleted_at IS NOT NULL", nativeQuery = true)
    Optional<MenuCategory> findDeletedById(@Param("id") String id);

    @Query(value = "SELECT * FROM menu_categories WHERE deleted_at IS NOT NULL " +
            "AND (:search IS NULL OR :search = '' " +
            "OR LOWER(category_name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(description) LIKE LOWER(CONCAT('%', :search, '%')))",
            countQuery = "SELECT COUNT(*) FROM menu_categories WHERE deleted_at IS NOT NULL " +
                    "AND (:search IS NULL OR :search = '' " +
                    "OR LOWER(category_name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                    "OR LOWER(description) LIKE LOWER(CONCAT('%', :search, '%')))",
            nativeQuery = true)
    Page<MenuCategory> findTrashWithFilter(@Param("search") String search, Pageable pageable);

    @Query(value = "SELECT mc.id as categoryId, mc.category_name as categoryName, " +
            "COUNT(d.id) FILTER (WHERE d.deleted_at IS NULL) as totalDishes " +
            "FROM menu_categories mc " +
            "LEFT JOIN dishes d ON mc.id = d.category_id " +
            "WHERE mc.deleted_at IS NULL " +
            "GROUP BY mc.id, mc.category_name " +
            "ORDER BY totalDishes DESC", nativeQuery = true)
    List<MenuCategorySummaryProjection> getMenuCategoryAnalytics();
}