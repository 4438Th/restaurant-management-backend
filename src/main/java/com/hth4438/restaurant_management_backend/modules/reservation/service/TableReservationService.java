package com.hth4438.restaurant_management_backend.modules.reservation.service;

import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.dto.response.CursorPageResponse;
import com.hth4438.restaurant_management_backend.common.util.PageUtils;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderCreateRequest;
import com.hth4438.restaurant_management_backend.modules.order.service.OrderService;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationCancelRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationCreateRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationFilterRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.response.TableReservationResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.reservation.mapper.TableReservationMapper;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationRepository;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationSpecification;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class TableReservationService {

    TableReservationRepository reservationRepository;
    TableReservationMapper reservationMapper;
    TableRepository tableRepository;
    OrderService orderService;

    @Value("${restaurant.reservation.meal-duration:2h}")
    @NonFinal
    Duration mealDuration;
    @Value("${restaurant.reservation.pending-timeout:15m}")
    @NonFinal
    Duration pendingTimeout;

    public void autoCancelExpiredReservations() {
        Instant threshold = Instant.now().minus(pendingTimeout);
        String autoCancelReason = "Hệ thống tự động hủy do quá thời hạn xác nhận (" + pendingTimeout.toMinutes() + " phút)";

        int updatedCount = reservationRepository.bulkUpdateExpiredStatus(
                TableReservationStatus.PENDING,
                TableReservationStatus.CANCELLED,
                autoCancelReason,
                threshold
        );

        if (updatedCount > 0) {
            log.info("System Scheduler: Đã tự động hủy {} lịch đặt bàn do quá hạn xác nhận.", updatedCount);
        }
    }

    public TableReservationResponse create(TableReservationCreateRequest request) {
        Table table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));

        validateReservation(table, request.getGuestCount(), request.getReservationTime(), null);

        TableReservation reservation = reservationMapper.toTableReservation(request);
        reservation.setTable(table);
        reservation.setStatus(TableReservationStatus.PENDING);

        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public CursorPageResponse<TableReservationResponse> getAll(TableReservationFilterRequest request) {
        Specification<TableReservation> spec = Specification
                .where(TableReservationSpecification.hasStatus(request.getStatus()))
                .and(TableReservationSpecification.hasSearchText(request.getSearch()));

        return PageUtils.toCursorPage(
                reservationRepository,
                spec,
                "id",
                TableReservation::getId,
                request.getCursor(),
                request.getSize(),
                request.getDirection(),
                reservationMapper::toTableReservationResponse
        );
    }

    public TableReservationResponse confirm(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.PENDING) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_CONFIRMATION);
        }

        reservation.setStatus(TableReservationStatus.CONFIRMED);

        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    public TableReservationResponse update(String id, TableReservationUpdateRequest request) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (isStatusFinalized(reservation.getStatus())) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_UPDATE);
        }

        String targetTableId = request.getTableId() != null ? request.getTableId() : reservation.getTable().getId();
        LocalDateTime targetTime = request.getReservationTime() != null ? request.getReservationTime() : reservation.getReservationTime();
        Integer targetGuestCount = request.getGuestCount() != null ? request.getGuestCount() : reservation.getGuestCount();

        Table targetTable = reservation.getTable();
        if (request.getTableId() != null && !request.getTableId().equals(targetTable.getId())) {
            targetTable = tableRepository.findById(request.getTableId())
                    .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));
        }

        validateReservation(targetTable, targetGuestCount, targetTime, reservation.getId());

        reservationMapper.updateTableReservation(request, reservation);
        reservation.setTable(targetTable);

        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    public TableReservationResponse arrive(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.CONFIRMED
                && reservation.getStatus() != TableReservationStatus.DELAYED) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_ARRIVAL);
        }

        reservation.setStatus(TableReservationStatus.ARRIVED);

        reservation.getTable().setStatus(TableStatus.OCCUPIED);

        OrderCreateRequest orderCreateRequest = OrderCreateRequest.builder()
                .tableId(reservation.getTable().getId())
                .reservationId(reservation.getId())
                .customerName(reservation.getCustomerName())
                .customerPhone(reservation.getCustomerPhone())
                .build();

        orderService.create(orderCreateRequest);

        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    public TableReservationResponse complete(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.ARRIVED) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_COMPLETION);
        }

        reservation.setStatus(TableReservationStatus.COMPLETED);

        reservation.getTable().setStatus(TableStatus.AVAILABLE);

        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    public TableReservationResponse noShow(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.CONFIRMED
                && reservation.getStatus() != TableReservationStatus.DELAYED) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_NO_SHOW);
        }

        reservation.setStatus(TableReservationStatus.NO_SHOW);
        reservation.getTable().setStatus(TableStatus.AVAILABLE);

        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    public TableReservationResponse cancel(String id, TableReservationCancelRequest request) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.PENDING
                && reservation.getStatus() != TableReservationStatus.NO_SHOW
                && reservation.getStatus() != TableReservationStatus.CONFIRMED) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_CANCELLATION);
        }

        reservation.setStatus(TableReservationStatus.CANCELLED);
        reservation.setCancelReason(request.getCancelReason());
        reservation.getTable().setStatus(TableStatus.AVAILABLE);

        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    private void validateReservation(Table table, int guestCount, LocalDateTime reservationTime, String excludeReservationId) {
        if (table.getCapacity() < guestCount) {
            throw new AppException(ErrorCode.RESERVATION_CAPACITY_INSUFFICIENT);
        }

        if (isOverlappingReservation(reservationTime, table.getId(), excludeReservationId)) {
            throw new AppException(ErrorCode.RESERVATION_TIME_DUPLICATED);
        }
    }

    private boolean isStatusFinalized(TableReservationStatus status) {
        return status == TableReservationStatus.CANCELLED ||
                status == TableReservationStatus.COMPLETED ||
                status == TableReservationStatus.NO_SHOW;
    }

    private boolean isOverlappingReservation(LocalDateTime reservationTime, String tableId, String excludeReservationId) {
        LocalDateTime endTime = reservationTime.plus(mealDuration);
        LocalDateTime startTimeMinusDuration = reservationTime.minus(mealDuration);

        return reservationRepository.existsOverlappingReservation(
                tableId,
                endTime,
                startTimeMinusDuration,
                excludeReservationId
        );
    }
}