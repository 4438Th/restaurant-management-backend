package com.hth4438.restaurant_management_backend.modules.reservation.service;

import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.dto.response.CursorPageResponse;
import com.hth4438.restaurant_management_backend.common.util.PageUtils;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.reservation.config.ReservationProperties;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.*;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.response.TableReservationResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.reservation.event.CreateReservationEventCommand;
import com.hth4438.restaurant_management_backend.modules.reservation.event.ReservationCheckInEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.event.ReservationCreatedEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.event.ReservationDepositCalculatedEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.mapper.ReservationPaymentMapper;
import com.hth4438.restaurant_management_backend.modules.reservation.mapper.TableReservationMapper;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationRepository;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationSpecification;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import com.hth4438.restaurant_management_backend.modules.table.service.TableService;
import jakarta.persistence.EntityManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class TableReservationService {

    TableReservationRepository reservationRepository;
    TableReservationMapper reservationMapper;
    TableService tableService;
    ReservationPaymentMapper reservationPaymentMapper;

    ReservationProperties reservationProperties;
    ApplicationEventPublisher eventPublisher;
    EntityManager entityManager;

    @Transactional
    public TableReservationResponse create(TableReservationCreateRequest request) {
        Table table = tableService.getEntityById(request.getTableId());

        validateReservation(table, request.getGuestCount(), request.getReservationTime(), null);

        TableReservation reservation = reservationMapper.toTableReservation(request);
        reservation.setTable(table);
        reservation.setStatus(TableReservationStatus.PENDING);

        BigDecimal seatDeposit = reservationProperties.getBaseGuestDeposit()
                .multiply(BigDecimal.valueOf(request.getGuestCount()));
        reservation.setDepositAmount(seatDeposit);

        TableReservation savedReservation = reservationRepository.save(reservation);

        boolean hasPreOrders = request.getPreOrderItems() != null && !request.getPreOrderItems().isEmpty();

        if (hasPreOrders) {
            List<ReservationCreatedEvent.PreOrderItemPayload> preOrderPayloads = request.getPreOrderItems().stream()
                    .map(item -> ReservationCreatedEvent.PreOrderItemPayload.builder()
                            .dishId(item.getDishId())
                            .quantity(item.getQuantity())
                            .note(item.getNote())
                            .build())
                    .toList();

            CreateReservationEventCommand command = new CreateReservationEventCommand(savedReservation, preOrderPayloads);
            ReservationCreatedEvent event = reservationPaymentMapper.toReservationCreatedEvent(command);

            eventPublisher.publishEvent(event);
        } else {
            ReservationDepositCalculatedEvent depositCalculatedEvent = new ReservationDepositCalculatedEvent(
                    savedReservation.getId(),
                    savedReservation.getCustomerName(),
                    savedReservation.getCustomerPhone(),
                    seatDeposit
            );

            eventPublisher.publishEvent(depositCalculatedEvent);
        }

        TableReservation finalReservation = getEntityById(savedReservation.getId());
        return reservationMapper.toTableReservationResponse(finalReservation);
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

    @Transactional(readOnly = true)
    public TableReservation getEntityById(String id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public TableReservationResponse getById(String id) {
        TableReservation reservation = getEntityById(id);
        return reservationMapper.toTableReservationResponse(reservation);
    }

    public TableReservationResponse confirmDeposit(String id, ConfirmDepositRequest request) {
        TableReservation reservation = getEntityById(id);

        if (reservation.getStatus() != TableReservationStatus.PENDING) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_CONFIRMATION);
        }

        validateDepositAmount(request.getDepositAmount(), reservation);

        reservation.setIsDepositPaid(true);
        reservation.setDepositAmount(request.getDepositAmount());
        reservation.setDepositMethod(request.getPaymentMethod());
        reservation.setDepositPaidAt(LocalDateTime.now());
        reservation.setDepositTransactionRef(request.getTransactionRef());
        reservation.setStatus(TableReservationStatus.CONFIRMED);

        if (reservation.getPreOrder() != null) {
            reservation.getPreOrder().setDepositAmount(request.getDepositAmount());
        }

        TableReservation savedReservation = reservationRepository.saveAndFlush(reservation);

        return reservationMapper.toTableReservationResponse(savedReservation);
    }

    public TableReservationResponse update(String id, TableReservationUpdateRequest request) {
        TableReservation reservation = getEntityById(id);

        if (isStatusFinalized(reservation.getStatus())) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_UPDATE);
        }

        validateModificationWindow(reservation.getReservationTime());

        LocalDateTime targetTime = request.getReservationTime() != null ? request.getReservationTime() : reservation.getReservationTime();
        Integer targetGuestCount = request.getGuestCount() != null ? request.getGuestCount() : reservation.getGuestCount();

        Table targetTable = reservation.getTable();
        if (request.getTableId() != null && !request.getTableId().equals(targetTable.getId())) {
            targetTable = tableService.getEntityById(request.getTableId());
        }

        validateReservation(targetTable, targetGuestCount, targetTime, reservation.getId());

        reservationMapper.updateTableReservation(request, reservation);
        reservation.setTable(targetTable);

        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    public TableReservationResponse checkIn(String id) {
        TableReservation reservation = getEntityById(id);

        validateCheckInConditions(reservation);

        reservation.setStatus(TableReservationStatus.ARRIVED);
        tableService.updateStatus(reservation.getTable().getId(), TableStatus.OCCUPIED);
        TableReservation savedReservation = reservationRepository.save(reservation);

        eventPublisher.publishEvent(new ReservationCheckInEvent(savedReservation));

        return reservationMapper.toTableReservationResponse(savedReservation);
    }

    public TableReservationResponse complete(String id) {
        TableReservation reservation = getEntityById(id);
        if (reservation.getStatus() != TableReservationStatus.ARRIVED) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_COMPLETION);
        }
        reservation.setStatus(TableReservationStatus.COMPLETED);
        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    public TableReservationResponse noShow(String id) {
        TableReservation reservation = getEntityById(id);

        if (reservation.getStatus() != TableReservationStatus.CONFIRMED) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_NO_SHOW);
        }

        reservation.setStatus(TableReservationStatus.NO_SHOW);
        if (reservation.getTable() != null) {
            tableService.updateStatus(reservation.getTable().getId(), TableStatus.AVAILABLE);
        }

        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    public TableReservationResponse cancel(String id, TableReservationCancelRequest request) {
        TableReservation reservation = getEntityById(id);

        if (reservation.getStatus() != TableReservationStatus.PENDING
                && reservation.getStatus() != TableReservationStatus.NO_SHOW
                && reservation.getStatus() != TableReservationStatus.CONFIRMED) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_CANCELLATION);
        }

        validateModificationWindow(reservation.getReservationTime());

        reservation.setStatus(TableReservationStatus.CANCELLED);
        reservation.setCancelReason(request.getCancelReason());
        if (reservation.getTable() != null) {
            tableService.updateStatus(reservation.getTable().getId(), TableStatus.AVAILABLE);
        }

        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    public void autoCancelUnconfirmedReservations() {
        Instant threshold = Instant.now().minus(reservationProperties.getUnconfirmedTimeout());
        String autoCancelReason = "Hệ thống tự động hủy do quá thời hạn xác nhận";

        int updatedCount = reservationRepository.bulkUpdateExpiredStatus(
                TableReservationStatus.PENDING,
                TableReservationStatus.CANCELLED,
                autoCancelReason,
                threshold
        );

        if (updatedCount > 0) {
            log.info("Reservation Scheduler: Đã tự động hủy {} lịch đặt bàn do quá hạn xác nhận.", updatedCount);
        }
    }

    public void autoMarkNoShowReservations() {
        LocalDateTime threshold = LocalDateTime.now().minus(reservationProperties.getLateCheckInWindow());

        int updatedCount = reservationRepository.bulkUpdateNoShowStatus(
                TableReservationStatus.CONFIRMED,
                TableReservationStatus.NO_SHOW,
                threshold
        );

        if (updatedCount > 0) {
            log.info("Reservation Scheduler: Đã tự động chuyển {} lịch đặt bàn quá hạn check-in sang NO_SHOW.", updatedCount);
        }
    }

    private void validateReservation(Table table, int guestCount, LocalDateTime reservationTime, String excludeReservationId) {
        if (reservationTime == null) {
            throw new AppException(ErrorCode.FIELD_REQUIRED);
        }

        LocalDateTime now = LocalDateTime.now();

        if (reservationProperties.getMinAdvance() != null) {
            LocalDateTime minAllowedTime = now.plus(reservationProperties.getMinAdvance());
            if (reservationTime.isBefore(minAllowedTime)) {
                throw new AppException(ErrorCode.RESERVATION_TIME_TOO_EARLY);
            }
        }

        if (reservationProperties.getMaxAdvance() != null) {
            LocalDateTime maxAllowedTime = now.plus(reservationProperties.getMaxAdvance());
            if (reservationTime.isAfter(maxAllowedTime)) {
                throw new AppException(ErrorCode.RESERVATION_TIME_TOO_LATE);
            }
        }

        if (table.getCapacity() < guestCount) {
            throw new AppException(ErrorCode.RESERVATION_CAPACITY_INSUFFICIENT);
        }

        if (isOverlappingReservation(reservationTime, table.getId(), excludeReservationId)) {
            throw new AppException(ErrorCode.RESERVATION_TIME_DUPLICATED);
        }
    }

    private void validateModificationWindow(LocalDateTime reservationTime) {
        if (reservationProperties.getPreOrderCutoffWindow() != null) {
            LocalDateTime cutoffTime = reservationTime.minus(reservationProperties.getPreOrderCutoffWindow());
            if (LocalDateTime.now().isAfter(cutoffTime)) {
                throw new AppException(ErrorCode.RESERVATION_MODIFICATION_CUTOFF_EXCEEDED);
            }
        }
    }

    private void validateDepositAmount(BigDecimal depositInput, TableReservation reservation) {
        BigDecimal minRequiredDeposit = reservation.getDepositAmount();

        if (depositInput.compareTo(minRequiredDeposit) < 0) {
            throw new AppException(ErrorCode.DEPOSIT_AMOUNT_INSUFFICIENT);
        }

        BigDecimal maxAllowedDeposit = minRequiredDeposit;
        if (reservation.getPreOrder() != null && reservation.getPreOrder().getTotalAmount() != null) {
            maxAllowedDeposit = maxAllowedDeposit.add(reservation.getPreOrder().getTotalAmount());
        }

        if (depositInput.compareTo(maxAllowedDeposit) > 0) {
            throw new AppException(ErrorCode.DEPOSIT_AMOUNT_EXCEEDED);
        }
    }

    private void validateCheckInConditions(TableReservation reservation) {
        if (reservation.getStatus() != TableReservationStatus.CONFIRMED) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_ARRIVAL);
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reservationTime = reservation.getReservationTime();

        LocalDateTime minAllowedCheckIn = reservationTime.minus(reservationProperties.getEarlyCheckInWindow());
        LocalDateTime maxAllowedCheckIn = reservationTime.plus(reservationProperties.getLateCheckInWindow());

        if (now.isBefore(minAllowedCheckIn)) {
            throw new AppException(ErrorCode.RESERVATION_CHECK_IN_TOO_EARLY);
        }

        if (now.isAfter(maxAllowedCheckIn)) {
            throw new AppException(ErrorCode.RESERVATION_CHECK_IN_TOO_LATE);
        }

        if (reservation.getTable().getStatus() != TableStatus.AVAILABLE) {
            throw new AppException(ErrorCode.RESERVATION_CHECK_IN_TABLE_NOT_READY);
        }
    }

    private boolean isStatusFinalized(TableReservationStatus status) {
        return status == TableReservationStatus.CANCELLED ||
                status == TableReservationStatus.COMPLETED ||
                status == TableReservationStatus.NO_SHOW;
    }

    private boolean isOverlappingReservation(LocalDateTime reservationTime, String tableId, String excludeReservationId) {
        LocalDateTime endTime = reservationTime.plus(reservationProperties.getMealDuration());
        LocalDateTime startTimeMinusDuration = reservationTime.minus(reservationProperties.getMealDuration());

        return reservationRepository.existsOverlappingReservation(
                tableId,
                endTime,
                startTimeMinusDuration,
                excludeReservationId
        );
    }
}