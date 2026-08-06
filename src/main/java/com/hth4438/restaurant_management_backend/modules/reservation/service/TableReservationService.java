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

    @Value("${restaurant.business.meal-duration:PT2H}")
    @NonFinal
    Duration mealDuration;

    public TableReservationResponse create(TableReservationCreateRequest request) {
        Table table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));

        if (table.getStatus() != TableStatus.AVAILABLE) {
            throw new AppException(ErrorCode.TABLE_BOOKING_UNAVAILABLE);
        }
        if (table.getCapacity() < request.getGuestCount()) {
            throw new AppException(ErrorCode.RESERVATION_CAPACITY_INSUFFICIENT);
        }
        if (isOverlappingReservation(request.getReservationTime(), table.getId(), null)) {
            throw new AppException(ErrorCode.RESERVATION_TIME_DUPLICATED);
        }

        TableReservation reservation = reservationMapper.toTableReservation(request);
        reservation.setTable(table);

        // Tạo mới mặc định là PENDING để chờ Nhà hàng xác nhận (có thể linh hoạt dựa theo luồng của bạn)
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

    /**
     * Xác nhận đơn đặt bàn -> Chuyển từ PENDING sang CONFIRMED
     */
    public TableReservationResponse confirm(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        // 1. Kiểm tra trạng thái đơn phải là PENDING
        if (reservation.getStatus() != TableReservationStatus.PENDING) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_CONFIRMATION);
        }

        // 2. Re-validate xem thời gian đó có bị trùng với đơn khác đã confirm trước đó hay không
        if (isOverlappingReservation(reservation.getReservationTime(), reservation.getTable().getId(), reservation.getId())) {
            throw new AppException(ErrorCode.RESERVATION_TIME_DUPLICATED);
        }

        reservation.setStatus(TableReservationStatus.CONFIRMED);

        // Tùy chọn: Đổi trạng thái bàn sang RESERVED nếu muốn giữ bàn sớm
        // reservation.getTable().setStatus(TableStatus.RESERVED);

        return reservationMapper.toTableReservationResponse(reservationRepository.saveAndFlush(reservation));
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

        Table currentTable = reservation.getTable();
        if (request.getTableId() != null && !request.getTableId().equals(currentTable.getId())) {
            currentTable = tableRepository.findById(request.getTableId())
                    .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));
        }

        if (currentTable.getCapacity() < targetGuestCount) {
            throw new AppException(ErrorCode.RESERVATION_CAPACITY_INSUFFICIENT);
        }

        if (isOverlappingReservation(targetTime, targetTableId, reservation.getId())) {
            throw new AppException(ErrorCode.RESERVATION_TIME_DUPLICATED);
        }

        reservationMapper.updateTableReservation(request, reservation);
        reservation.setTable(currentTable);
        return reservationMapper.toTableReservationResponse(reservationRepository.saveAndFlush(reservation));
    }

    /**
     * Khách đến nhận bàn -> Cập nhật trạng thái Reservation sang ARRIVED -> Tự động mở bàn & tạo Order
     */
    public TableReservationResponse arrive(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.CONFIRMED
                && reservation.getStatus() != TableReservationStatus.DELAYED) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_ARRIVAL);
        }

        reservation.setStatus(TableReservationStatus.ARRIVED);
        reservationRepository.saveAndFlush(reservation);

        // Gọi OrderService tạo Order và chuyển bàn sang OCCUPIED
        OrderCreateRequest orderCreateRequest = OrderCreateRequest.builder()
                .tableId(reservation.getTable().getId())
                .reservationId(reservation.getId())
                .customerName(reservation.getCustomerName())
                .customerPhone(reservation.getCustomerPhone())
                .build();

        orderService.create(orderCreateRequest);

        return reservationMapper.toTableReservationResponse(reservation);
    }

    public TableReservationResponse complete(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.ARRIVED) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_COMPLETION);
        }

        reservation.setStatus(TableReservationStatus.COMPLETED);
        return reservationMapper.toTableReservationResponse(reservationRepository.saveAndFlush(reservation));
    }

    public TableReservationResponse noShow(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.CONFIRMED
                && reservation.getStatus() != TableReservationStatus.DELAYED) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_NO_SHOW);
        }

        reservation.setStatus(TableReservationStatus.NO_SHOW);

        // Trả trạng thái bàn về AVAILABLE nếu trước đó bàn bị khóa dạng RESERVED
        if (reservation.getTable().getStatus() == TableStatus.RESERVED) {
            reservation.getTable().setStatus(TableStatus.AVAILABLE);
        }

        return reservationMapper.toTableReservationResponse(reservationRepository.saveAndFlush(reservation));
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

        // Trả trạng thái bàn về AVAILABLE nếu trước đó bàn bị khóa dạng RESERVED
        if (reservation.getTable().getStatus() == TableStatus.RESERVED) {
            reservation.getTable().setStatus(TableStatus.AVAILABLE);
        }

        return reservationMapper.toTableReservationResponse(reservationRepository.saveAndFlush(reservation));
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