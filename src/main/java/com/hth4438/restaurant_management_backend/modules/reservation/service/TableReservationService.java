package com.hth4438.restaurant_management_backend.modules.reservation.service;

import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import com.hth4438.restaurant_management_backend.common.dto.PageResponse;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationRepository;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationSpecification;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationCreateRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.response.TableReservationResponse;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.reservation.mapper.TableReservationMapper;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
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
    TableRepository tableRepository;
    @Value("${restaurant.business.meal-duration}")
    @NonFinal
    Duration mealDuration;

    public TableReservationResponse create(TableReservationCreateRequest request) {
        Table table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_NOT_FOUND));
        LocalDateTime startTime = request.getReservationTime();
        LocalDateTime endTime = startTime.plus(mealDuration);
        long durationInMinutes = mealDuration.toMinutes();
        boolean isOverlapped = reservationRepository.existsOverlappingReservation(
                table.getId(),
                startTime,
                endTime,
                "",
                durationInMinutes
        );
        if (isOverlapped) {
            throw new AppException(ErrorCode.RESERVATION_TIME_DUPLICATED);
        }
        TableReservation reservation = reservationMapper.toTableReservation(request);
        reservation.setTable(table);
        return reservationMapper.toTableReservationResponse(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public PageResponse<TableReservationResponse> getAll(int page, int size, String search, String status) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());

        Specification<TableReservation> spec = Specification
                .where(TableReservationSpecification.hasStatus(status))
                .and(TableReservationSpecification.hasSearchText(search));

        Page<TableReservation> reservationPage = reservationRepository.findAll(spec, pageable);

        List<TableReservationResponse> responses = reservationPage.getContent()
                .stream()
                .map(reservationMapper::toTableReservationResponse)
                .toList();

        return PageResponse.of(reservationPage, responses);
    }

    public TableReservationResponse update(String id, TableReservationUpdateRequest request) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_NOT_FOUND));
        reservationMapper.updateTableReservation(request, reservation);

        if (request.getTableId() != null &&
                (reservation.getTable() == null || !request.getTableId().equals(reservation.getTable().getId()))) {
            Table newTable = tableRepository.findById(request.getTableId())
                    .orElseThrow(() -> new AppException(ErrorCode.TABLE_NOT_FOUND));
            reservation.setTable(newTable);
        }
        return reservationMapper.toTableReservationResponse(reservationRepository.saveAndFlush(reservation));
    }

    public void delete(String id) {
        TableReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_NOT_FOUND));
        if (reservation.getDeletedAt() != null)
            throw new AppException(ErrorCode.RESERVATION_ALREADY_DELETED);
        reservation.setStatus(TableReservationStatus.CANCELLED);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentModifier = (authentication != null &&
                authentication.isAuthenticated() &&
                !(authentication instanceof AnonymousAuthenticationToken))
                ? authentication.getName()
                : "ANONYMOUS";
        reservation.setDeletedBy(currentModifier);
        reservation.setDeletedAt(Instant.now());
        reservationRepository.saveAndFlush(reservation);
    }

    public void restore(String id) {
        TableReservation reservation = reservationRepository.findByIdIncludeDeleted(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_NOT_FOUND));
        if (reservation.getDeletedAt() == null) {
            throw new AppException(ErrorCode.RESERVATION_NOT_DELETED);
        }
        reservation.setDeletedAt(null);
        reservation.setDeletedBy(null);
        reservation.setStatus(TableReservationStatus.PENDING);
        reservationRepository.saveAndFlush(reservation);
    }

    @Transactional(readOnly = true)
    public PageResponse<TableReservationResponse> getTrash(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<TableReservation> trashPage = reservationRepository.findTrashWithFilter(search, pageable);

        List<TableReservationResponse> responses = trashPage.getContent()
                .stream()
                .map(reservationMapper::toTableReservationResponse)
                .toList();

        return PageResponse.of(trashPage, responses);
    }
}
