package com.hth4438.restaurant_management_backend.modules.menu.repository;

import com.hth4438.restaurant_management_backend.modules.menu.entity.Dish;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DishRepository extends JpaRepository<Dish, String>, JpaSpecificationExecutor<Dish> {
    boolean existsByDishName(String dishName);

    @Query(value = "SELECT * FROM dishes WHERE id = :id", nativeQuery = true)
    Optional<Dish> findByIdIncludeDeleted(@Param("id") String id);

    @Query(value = "SELECT * FROM dishes d WHERE d.deleted_at IS NOT NULL " +
            "AND (:search IS NULL OR d.dish_name ILIKE %:search% OR d.dish_name ILIKE %:search%)" +
            "ORDER BY d.deleted_at DESC",
            countQuery = "SELECT count(*) FROM dishes d WHERE d.deleted_at IS NOT NULL " +
                    "AND (:search IS NULL OR d.dish_name ILIKE %:search% OR d.dish_name ILIKE %:search%)",
            nativeQuery = true)
    Page<Dish> findTrashWithFilter(@Param("search") String search, Pageable pageable);

    @Query(value = "SELECT " +
            "COUNT(*) as totalCount, " +
            "COUNT(CASE WHEN status = 'AVAILABLE' AND deleted_at IS NULL THEN 1 END) as availableCount, " +
            "COUNT(CASE WHEN status = 'ARCHIVED' AND deleted_at IS NULL THEN 1 END) as archivedCount, " +
            "COUNT(CASE WHEN status = 'OUT_OF_STOCK' AND deleted_at IS NULL THEN 1 END) as outOfStockCount, " +
            "COUNT(CASE WHEN status = 'DISCONTINUED' AND deleted_at IS NULL THEN 1 END) as discontinuedCount, " +
            "COUNT(CASE WHEN status = 'DELETED' OR deleted_at IS NOT NULL THEN 1 END) as deletedCount, " +
            "COUNT(CASE WHEN type = 'FOOD' AND deleted_at IS NULL THEN 1 END) as foodCount, " +
            "COUNT(CASE WHEN type = 'BEVERAGE' AND deleted_at IS NULL THEN 1 END) as beverageCount, " +
            "COUNT(CASE WHEN type = 'OTHER' AND deleted_at IS NULL THEN 1 END) as otherCount " +
            "FROM dishes", nativeQuery = true)
    DishSummaryProjection getDishSummaryAnalytics();
}
