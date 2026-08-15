package com.hth4438.restaurant_management_backend.modules.table.service;

import com.hth4438.restaurant_management_backend.common.constant.business.TableArea;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableType;
import com.hth4438.restaurant_management_backend.common.dto.response.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.common.util.PageUtils;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableCreateRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableFilterRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableUpdateStatusRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.response.TableAnalyticsResponse;
import com.hth4438.restaurant_management_backend.modules.table.dto.response.TableResponse;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import com.hth4438.restaurant_management_backend.modules.table.mapper.TableMapper;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableRepository;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableSpecification;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableSummaryProjection;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class TableService {

    TableRepository tableRepository;
    TableMapper tableMapper;

    public TableResponse create(TableCreateRequest request) {
        if (tableRepository.existsByTableName(request.getTableName())) {
            throw new AppException(ErrorCode.TABLE_NAME_ALREADY_EXISTS);
        }
        Table table = tableMapper.toTable(request);
        return tableMapper.toTableResponse(tableRepository.save(table));
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<TableResponse> getAll(TableFilterRequest request) {
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<Table> spec = Specification.where(TableSpecification.hasSearchText(request.getSearch()))
                .and(TableSpecification.hasStatus(request.getStatus()))
                .and(TableSpecification.hasType(request.getType()))
                .and(TableSpecification.hasArea(request.getArea()));

        OffsetPageResponse<TableResponse> pageResponse = PageUtils.toOffsetPage(tableRepository, spec, pageable, tableMapper::toTableResponse);

        if (pageResponse.getData() == null || pageResponse.getData().isEmpty()) {
            return pageResponse;
        }

        populateNextReservationTimes(pageResponse.getData());

        return pageResponse;
    }

    @Transactional(readOnly = true)
    public TableResponse getById(String id) {
        Table table = getEntityById(id);
        return tableMapper.toTableResponse(table);
    }

    @Transactional(readOnly = true)
    public Table getEntityById(String id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));
    }

    public TableResponse update(String id, TableUpdateRequest request) {
        Table table = getEntityById(id);

        tableMapper.updateTable(request, table);
        return tableMapper.toTableResponse(tableRepository.saveAndFlush(table));
    }

    public void updateStatus(String id, TableStatus status) {
        Table table = getEntityById(id);

        if (table.getStatus() == status) {
            return;
        }

        table.setStatus(status);
        tableRepository.save(table);
    }

    public TableResponse updateStatus(String id, TableUpdateStatusRequest request) {
        Table table = getEntityById(id);

        if (table.getStatus() != request.getStatus()) {
            table.setStatus(request.getStatus());
            tableRepository.save(table);
        }

        return tableMapper.toTableResponse(table);
    }

    public void delete(String id) {
        Table table = getEntityById(id); // Tái sử dụng getEntityById

        if (!table.getStatus().canDelete()) {
            throw new AppException(ErrorCode.TABLE_STATUS_INVALID_FOR_DELETION);
        }

        table.softDelete();
        tableRepository.delete(table);
    }

    public void restore(String id) {
        Table table = tableRepository.findDeletedById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));

        if (!table.getStatus().canRestore()) {
            throw new AppException(ErrorCode.TABLE_STATUS_INVALID_FOR_RESTORATION);
        }

        table.restore();
        tableRepository.saveAndFlush(table);
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<TableResponse> getTrash(TableFilterRequest request) {
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Page<Table> trashPage = tableRepository.findTrashWithFilter(
                request.getSearch(),
                PageUtils.mapSortToNative(pageable)
        );

        List<TableResponse> responses = trashPage.getContent()
                .stream()
                .map(tableMapper::toTableResponse)
                .toList();

        return OffsetPageResponse.of(trashPage, responses);
    }

    @Transactional(readOnly = true)
    public TableAnalyticsResponse getAnalytics() {
        TableSummaryProjection projection = tableRepository.getTableSummaryAnalytics();

        Map<TableStatus, Long> statusMap = Map.of(
                TableStatus.AVAILABLE, projection.getAvailableCount(),
                TableStatus.OCCUPIED, projection.getOccupiedCount(),
                TableStatus.MAINTENANCE, projection.getMaintenanceCount(),
                TableStatus.DELETED, projection.getDeletedCount()
        );

        Map<TableType, Long> typeMap = Map.of(
                TableType.STANDARD, projection.getStandardCount(),
                TableType.BOOTH_SOFA, projection.getBoothSofaCount(),
                TableType.HIGH_TOP, projection.getHighTopCount(),
                TableType.ROUND_BANQUET, projection.getRoundBanquetCount()
        );

        Map<TableArea, Long> areaMap = Map.of(
                TableArea.MAIN_HALL, projection.getMainHallCount(),
                TableArea.PRIVATE_ROOM, projection.getPrivateRoomCount(),
                TableArea.AIR_CONDITIONED, projection.getAirConditionedCount(),
                TableArea.ROOFTOP, projection.getRoofTopCount()
        );

        return TableAnalyticsResponse.builder()
                .totalTables(projection.getTotalCount())
                .totalByStatus(statusMap)
                .totalByType(typeMap)
                .totalByArea(areaMap)
                .build();
    }

    private void populateNextReservationTimes(List<TableResponse> tableResponses) {
        List<String> tableIds = tableResponses.stream()
                .map(TableResponse::getId)
                .toList();

        LocalDateTime now = LocalDateTime.now();
        List<Object[]> results = tableRepository.findNextReservationTimesForTables(tableIds, now);

        Map<String, LocalDateTime> reservationMap = results.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> {
                            Object timeObj = row[1];
                            if (timeObj instanceof Timestamp) {
                                return ((Timestamp) timeObj).toLocalDateTime();
                            }
                            return (LocalDateTime) timeObj;
                        },
                        (existing, replacement) -> existing
                ));

        tableResponses.forEach(res -> res.setNextReservationTime(reservationMap.get(res.getId())));
    }
}