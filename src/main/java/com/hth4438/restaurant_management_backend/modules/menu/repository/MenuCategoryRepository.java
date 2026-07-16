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

    @Query("SELECT mc FROM MenuCategory mc WHERE mc.id = :id")
    Optional<MenuCategory> findByIdIncludeDeleted(@Param("id") String id);

    @Query("SELECT mc FROM MenuCategory mc WHERE mc.deletedAt IS NOT NULL " +
            "AND (:search IS NULL OR :search = '' " +
            "     OR LOWER(mc.categoryName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "     OR LOWER(mc.description) LIKE LOWER(CONCAT('%', :search, '%')))")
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