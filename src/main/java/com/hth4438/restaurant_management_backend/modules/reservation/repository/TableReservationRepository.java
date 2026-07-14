package com.hth4438.restaurant_management_backend.modules.reservation.repository;

import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TableReservationRepository extends JpaRepository<TableReservation, String>, JpaSpecificationExecutor<TableReservation> {
    @Query(value = "SELECT * FROM table_reservations WHERE id = :id", nativeQuery = true)
    Optional<TableReservation> findByIdIncludeDeleted(@Param("id") String id);

    @Query(value = "SELECT tr.* FROM table_reservations tr " +
            "LEFT JOIN tables t ON tr.table_id = t.id " +
            "WHERE tr.deleted_at IS NOT NULL " +
            "AND (:search IS NULL OR tr.customer_name ILIKE %:search% OR tr.customer_phone ILIKE %:search% OR t.table_name ILIKE %:search%) " +
            "ORDER BY tr.deleted_at DESC",
            countQuery = "SELECT count(*) FROM table_reservations tr " +
                    "LEFT JOIN tables t ON tr.table_id = t.id " +
                    "WHERE tr.deleted_at IS NOT NULL " +
                    "AND (:search IS NULL OR tr.customer_name ILIKE %:search% OR tr.customer_phone ILIKE %:search% OR t.table_name ILIKE %:search%)",
            nativeQuery = true)
    Page<TableReservation> findTrashWithFilter(@Param("search") String search, Pageable pageable);

    @Query("SELECT COUNT(tr) > 0 FROM TableReservation tr " +
            "WHERE tr.table.id = :tableId " +
            "AND tr.status IN (com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus.CONFIRMED, " +
            "                  com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus.ARRIVED) " +
            "AND (:currentReservationId IS NULL OR tr.id != :currentReservationId) " +
            "AND tr.reservationTime < :endTime " +
            "AND tr.reservationTime > :startTimeMinusDuration")
    boolean existsOverlappingReservation(
            @Param("tableId") String tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("startTimeMinusDuration") LocalDateTime startTimeMinusDuration,
            @Param("currentReservationId") String currentReservationId
    );
}
