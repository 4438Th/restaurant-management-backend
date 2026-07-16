package com.hth4438.restaurant_management_backend.modules.reservation.repository;

import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface TableReservationRepository extends JpaRepository<TableReservation, String>, JpaSpecificationExecutor<TableReservation> {

    @Query("SELECT COUNT(tr) > 0 FROM TableReservation tr " +
            "WHERE tr.table.id = :tableId " +
            "AND tr.status IN (com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus.CONFIRMED, " +
            "                  com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus.ARRIVED) " +
            "AND (:currentReservationId IS NULL OR tr.id != :currentReservationId) " +
            "AND tr.reservationTime < :endTime " +
            "AND tr.reservationTime > :startTimeMinusDuration")
    boolean existsOverlappingReservation(
            @Param("tableId") String tableId,
            @Param("endTime") LocalDateTime endTime,
            @Param("startTimeMinusDuration") LocalDateTime startTimeMinusDuration,
            @Param("currentReservationId") String currentReservationId
    );
}