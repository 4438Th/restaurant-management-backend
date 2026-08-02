package com.hth4438.restaurant_management_backend.modules.reservation.service;

import com.hth4438.restaurant_management_backend.common.base.BaseServiceImpl;
import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.dto.CursorPageResponse;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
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
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class TableReservationService extends BaseServiceImpl<TableReservation, TableReservationResponse, String> {
    TableReservationRepository reservationRepository;
    TableReservationMapper reservationMapper;
    TableRepository tableRepository;
    @Value("${restaurant.business.meal-duration}")
    @NonFinal
    Duration mealDuration;

    @Override
    protected JpaRepository<TableReservation, String> getRepository() {
        return reservationRepository;
    }

    @Override
    protected JpaSpecificationExecutor<TableReservation> getSpecExecutor() {
        return reservationRepository;
    }

    @Override
    protected TableReservationResponse toDto(TableReservation entity) {
        return reservationMapper.toTableReservationResponse(entity);
    }

    @Override
    protected String getIdFieldName() {
        return "id";
    }

    @Override
    protected String rootIdExtractor(TableReservation entity) {
        return entity.getId();
    }

    @Override
    public void delete(String id) {
        throw new AppException(ErrorCode.SYSTEM_METHOD_NOT_ALLOWED);
    }

    public TableReservationResponse create(TableReservationCreateRequest request) {
        Table table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));
        if (table.getStatus() != TableStatus.AVAILABLE)
            throw new AppException(ErrorCode.TABLE_BOOKING_UNAVAILABLE);
        if (table.getCapacity() < request.getGuestCount())
            throw new AppException(ErrorCode.RESERVATION_CAPACITY_INSUFFICIENT);
        if (IsOverlappingReservation(request.getReservationTime(), table.getId(), null))
            throw new AppException(ErrorCode.RESERVATION_TIME_DUPLICATED);

        TableReservation reservation = reservationMapper.toTableReservation(request);
        reservation.setTable(table);
        reservation.setStatus(TableReservationStatus.CONFIRMED);
        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public CursorPageResponse<TableReservationResponse> getAll(TableReservationFilterRequest request) {
        Specification<TableReservation> spec = Specification
                .where(TableReservationSpecification.hasStatus(request.getStatus()))
                .and(TableReservationSpecification.hasSearchText(request.getSearch()));
        return getCursorPage(request.getLastId(), request.getLastCreatedAt(), request.getSize(), request.getDirection(), spec);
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
        if (request.getTableId() != null && !request.getTableId().equals(currentTable.getId()))
            currentTable = tableRepository.findById(request.getTableId())
                    .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));

        if (currentTable.getCapacity() < targetGuestCount)
            throw new AppException(ErrorCode.RESERVATION_CAPACITY_INSUFFICIENT);

        if (IsOverlappingReservation(targetTime, targetTableId, reservation.getId()))
            throw new AppException(ErrorCode.RESERVATION_TIME_DUPLICATED);

        reservationMapper.updateTableReservation(request, reservation);
        reservation.setTable(currentTable);
        return reservationMapper.toTableReservationResponse(reservationRepository.saveAndFlush(reservation));
    }

    public TableReservationResponse arrive(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.CONFIRMED)
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_ARRIVAL);

        reservation.setStatus(TableReservationStatus.ARRIVED);
        return reservationMapper.toTableReservationResponse(reservationRepository.saveAndFlush(reservation));
    }

    public TableReservationResponse complete(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.ARRIVED)
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_COMPLETION);

        reservation.setStatus(TableReservationStatus.COMPLETED);
        return reservationMapper.toTableReservationResponse(reservationRepository.saveAndFlush(reservation));
    }



    public TableReservationResponse noShow(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.CONFIRMED
                && reservation.getStatus() != TableReservationStatus.DELAYED
        ) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_NO_SHOW);
        }

        reservation.setStatus(TableReservationStatus.NO_SHOW);
        return reservationMapper.toTableReservationResponse(reservationRepository.saveAndFlush(reservation));
    }

    public TableReservationResponse cancel(String id, TableReservationCancelRequest request) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        if (reservation.getStatus() != TableReservationStatus.PENDING
                && reservation.getStatus() != TableReservationStatus.NO_SHOW
                && reservation.getStatus() != TableReservationStatus.CONFIRMED
        ) {
            throw new AppException(ErrorCode.RESERVATION_STATUS_INVALID_FOR_CANCELLATION);
        }
        reservation.setStatus(TableReservationStatus.CANCELLED);
        reservation.setCancelReason(request.getCancelReason());
        return reservationMapper.toTableReservationResponse(reservationRepository.saveAndFlush(reservation));
    }

    private boolean isStatusFinalized(TableReservationStatus status) {
        return status == TableReservationStatus.CANCELLED ||
                status == TableReservationStatus.COMPLETED ||
                status == TableReservationStatus.NO_SHOW;
    }

    private boolean IsOverlappingReservation(LocalDateTime reservationTime, String tableId, String excludeReservationId) {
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
