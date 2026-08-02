package com.hth4438.restaurant_management_backend.modules.table.service;

import com.hth4438.restaurant_management_backend.common.base.BaseServiceImpl;
import com.hth4438.restaurant_management_backend.common.constant.business.TableArea;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableType;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableCreateRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableFilterRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.response.TableAnalyticsResponse;
import com.hth4438.restaurant_management_backend.modules.table.dto.response.TableResponse;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import com.hth4438.restaurant_management_backend.modules.table.mapper.TableMapper;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableRepository;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableSpecification;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableSummaryProjection;
import jakarta.persistence.EntityManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class TableService extends BaseServiceImpl<Table, TableResponse, String> {
    TableRepository tableRepository;
    TableMapper tableMapper;
    EntityManager entityManager;
    @Override
    protected JpaRepository<Table, String> getRepository() {
        return tableRepository;
    }

    @Override
    protected JpaSpecificationExecutor<Table> getSpecExecutor() {
        return tableRepository;
    }

    @Override
    protected TableResponse toDto(Table entity) {
        return tableMapper.toTableResponse(entity);
    }

    @Override
    protected String getIdFieldName() {
        return "id";
    }

    @Override
    protected String rootIdExtractor(Table entity) {
        return entity.getId();
    }

    public TableResponse create(TableCreateRequest request) {
        if (tableRepository.existsByTableName(request.getTableName()))
            throw new AppException(ErrorCode.TABLE_NAME_ALREADY_EXISTS);
        var table = tableMapper.toTable(request);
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
        return getOffsetPage(spec, pageable);
    }

    public TableResponse update(String id, TableUpdateRequest request) {
        Table table = tableRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));
        tableMapper.updateTable(request, table);
        return tableMapper.toTableResponse(tableRepository.saveAndFlush(table));
    }

    @Override
    public void delete(String id) {
        Table table = tableRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));
        if (table.getStatus() == TableStatus.DELETED)
            throw new AppException(ErrorCode.TABLE_STATUS_INVALID_FOR_DELETION);
        super.delete(id);
    }

    public void restore(String id) {
        Table table = tableRepository.findByIdIncludeDeleted(id)
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_RECORD_NOT_FOUND));

        if (table.getDeletedAt() == null) {
            throw new AppException(ErrorCode.TABLE_STATUS_INVALID_FOR_RESTORATION);
        }
        table.restoreEntityState();
        tableRepository.saveAndFlush(table);
    }

    @Transactional(readOnly = true)
    public OffsetPageResponse<TableResponse> getTrash(TableFilterRequest request) {
        entityManager.unwrap(Session.class).disableFilter("excludeDeletedTableFilter");
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);
        Page<Table> trashPage = tableRepository.findTrashWithFilter(request.getSearch(), pageable);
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
                TableStatus.RESERVED, projection.getReservedCount(),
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
}
