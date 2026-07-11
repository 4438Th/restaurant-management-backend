package com.hth4438.restaurant_management_backend.modules.table;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TableRepository extends JpaRepository<Table, String>, JpaSpecificationExecutor<Table> {
    boolean existsByTableName(String tableName);

    @Query(value = "SELECT * FROM tables WHERE id = :id", nativeQuery = true)
    Optional<Table> findByIdIncludeDeleted(@Param("id") String id);

    @Query(value = "SELECT * FROM tables t WHERE t.deleted_at IS NOT NULL " +
            "AND (:search IS NULL OR t.table_name ILIKE %:search% OR t.table_name ILIKE %:search%)" +
            "ORDER BY t.deleted_at DESC",
            countQuery = "SELECT count(*) FROM tables t WHERE t.deleted_at IS NOT NULL " +
                    "AND (:search IS NULL OR t.table_name ILIKE %:search% OR t.table_name ILIKE %:search%)",
            nativeQuery = true)
    Page<Table> findTrashWithFilter(@Param("search") String search, Pageable pageable);
}
