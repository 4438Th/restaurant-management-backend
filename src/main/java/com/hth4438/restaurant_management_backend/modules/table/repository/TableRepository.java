package com.hth4438.restaurant_management_backend.modules.table.repository;

import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TableRepository extends JpaRepository<Table, String>, JpaSpecificationExecutor<Table> {

    boolean existsByTableName(String tableName);

    @Query(value = "SELECT * FROM tables WHERE id = :id AND deleted_at IS NOT NULL", nativeQuery = true)
    Optional<Table> findDeletedById(@Param("id") String id);

    @Query(value = "SELECT * FROM tables WHERE deleted_at IS NOT NULL " +
            "AND (:search IS NULL OR :search = '' " +
            "OR LOWER(table_name) LIKE LOWER(CONCAT('%', :search, '%')))",
            countQuery = "SELECT COUNT(*) FROM tables WHERE deleted_at IS NOT NULL " +
                    "AND (:search IS NULL OR :search = '' " +
                    "OR LOWER(table_name) LIKE LOWER(CONCAT('%', :search, '%')))",
            nativeQuery = true)
    Page<Table> findTrashWithFilter(@Param("search") String search, Pageable pageable);

    @Query(value = "SELECT " +
            "COUNT(*) as totalCount, " +
            "COUNT(CASE WHEN status = 'AVAILABLE' AND deleted_at IS NULL THEN 1 END) as availableCount, " +
            "COUNT(CASE WHEN status = 'OCCUPIED' AND deleted_at IS NULL THEN 1 END) as occupiedCount, " +
            "COUNT(CASE WHEN status = 'RESERVED' AND deleted_at IS NULL THEN 1 END) as reservedCount, " +
            "COUNT(CASE WHEN status = 'MAINTENANCE' AND deleted_at IS NULL THEN 1 END) as maintenanceCount, " +
            "COUNT(CASE WHEN status = 'DELETED' OR deleted_at IS NOT NULL THEN 1 END) as deletedCount, " +

            "COUNT(CASE WHEN area = 'MAIN_HALL' AND deleted_at IS NULL THEN 1 END) as mainHallCount, " +
            "COUNT(CASE WHEN area = 'PRIVATE_ROOM' AND deleted_at IS NULL THEN 1 END) as privateRoomCount, " +
            "COUNT(CASE WHEN area = 'AIR_CONDITIONED' AND deleted_at IS NULL THEN 1 END) as airConditionedCount, " +
            "COUNT(CASE WHEN area = 'ROOFTOP' AND deleted_at IS NULL THEN 1 END) as roofTopCount, " +

            "COUNT(CASE WHEN type = 'STANDARD' AND deleted_at IS NULL THEN 1 END) as standardCount, " +
            "COUNT(CASE WHEN type = 'BOOTH_SOFA' AND deleted_at IS NULL THEN 1 END) as boothSofaCount, " +
            "COUNT(CASE WHEN type = 'HIGH_TOP' AND deleted_at IS NULL THEN 1 END) as highTopCount, " +
            "COUNT(CASE WHEN type = 'ROUND_BANQUET' AND deleted_at IS NULL THEN 1 END) as roundBanquetCount " +
            "FROM tables", nativeQuery = true)
    TableSummaryProjection getTableSummaryAnalytics();

    @Query(value = "SELECT table_id, MIN(reservation_time) FROM table_reservations " +
            "WHERE table_id IN (:tableIds) AND reservation_time >= :nowTime " +
            "AND status NOT IN ('CANCELLED', 'COMPLETED') " +
            "GROUP BY table_id", nativeQuery = true)
    List<Object[]> findNextReservationTimesForTables(
            @Param("tableIds") List<String> tableIds,
            @Param("nowTime") LocalDateTime nowTime
    );
}