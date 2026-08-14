package com.hth4438.restaurant_management_backend.modules.reservation.repository;

import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDateTime;

public interface TableReservationRepository extends JpaRepository<TableReservation, String>, JpaSpecificationExecutor<TableReservation> {

    @Query("SELECT COUNT(tr) > 0 FROM TableReservation tr " +
            "WHERE tr.table.id = :tableId " +
            "AND tr.status IN (" +
            "   com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus.PENDING, " +
            "   com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus.CONFIRMED, " +
            "   com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus.ARRIVED" +
            ") " +
            "AND (:currentReservationId IS NULL OR tr.id != :currentReservationId) " +
            "AND tr.reservationTime < :endTime " +
            "AND tr.reservationTime > :startTimeMinusDuration")
    boolean existsOverlappingReservation(
            @Param("tableId") String tableId,
            @Param("endTime") LocalDateTime endTime,
            @Param("startTimeMinusDuration") LocalDateTime startTimeMinusDuration,
            @Param("currentReservationId") String currentReservationId
    );

    @Modifying(clearAutomatically = true)
    @Query("UPDATE TableReservation tr " +
            "SET tr.status = :targetStatus, " +
            "    tr.cancelReason = :cancelReason " +
            "WHERE tr.status = :sourceStatus " +
            "AND tr.createdAt < :expiredBeforeThreshold")
    int bulkUpdateExpiredStatus(
            @Param("sourceStatus") TableReservationStatus sourceStatus,
            @Param("targetStatus") TableReservationStatus targetStatus,
            @Param("cancelReason") String cancelReason,
            @Param("expiredBeforeThreshold") Instant expiredBeforeThreshold
    );

    @Modifying(clearAutomatically = true)
    @Query("UPDATE TableReservation tr " +
            "SET tr.status = :targetStatus " +
            "WHERE tr.status = :sourceStatus " +
            "AND tr.reservationTime < :expiredThreshold")
    int bulkUpdateNoShowStatus(
            @Param("sourceStatus") TableReservationStatus sourceStatus,
            @Param("targetStatus") TableReservationStatus targetStatus,
            @Param("expiredThreshold") LocalDateTime expiredThreshold
    );
}