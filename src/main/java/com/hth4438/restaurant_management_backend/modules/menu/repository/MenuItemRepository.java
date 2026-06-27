package com.hth4438.restaurant_management_backend.modules.menu.repository;

import com.hth4438.restaurant_management_backend.modules.identity.entity.User;
import com.hth4438.restaurant_management_backend.modules.menu.entity.MenuItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MenuItemRepository extends JpaRepository<MenuItem, String>, JpaSpecificationExecutor<MenuItem> {
     boolean existsByItemName(String itemName);
    @Query(value = "SELECT * FROM menu_item WHERE id = :id", nativeQuery = true)
    Optional<MenuItem> findByIdIncludeDeleted(@Param("id") String id);
    @Query(value = "SELECT * FROM menu_item mi WHERE mi.deleted_at IS NOT NULL " +
            "AND (:search IS NULL OR mi.item_name ILIKE %:search% OR mi.item_name ILIKE %:search%)" +
            "ORDER BY mi.deleted_at DESC",
            countQuery = "SELECT count(*) FROM menu_item mi WHERE mi.deleted_at IS NOT NULL " +
                    "AND (:search IS NULL OR mi.item_name ILIKE %:search% OR mi.item_name ILIKE %:search%)",
            nativeQuery = true)
    Page<MenuItem> findTrashWithFilter(@Param("search") String search, Pageable pageable);
}
