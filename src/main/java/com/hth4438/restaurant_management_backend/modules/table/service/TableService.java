package com.hth4438.restaurant_management_backend.modules.table.service;

import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.dto.PageResponse;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableRepository;
import com.hth4438.restaurant_management_backend.modules.table.dto.response.TableResponse;
import com.hth4438.restaurant_management_backend.modules.table.repository.TableSpecification;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableUpdateRequest;
import com.hth4438.restaurant_management_backend.modules.table.dto.request.TableCreateRequest;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import com.hth4438.restaurant_management_backend.modules.table.mapper.TableMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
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

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class TableService {
    TableRepository tableRepository;
    TableMapper tableMapper;

    public TableResponse create(TableCreateRequest request) {
        if (tableRepository.existsByTableName(request.getTableName()))
            throw new AppException(ErrorCode.TABLE_ALREADY_EXISTS);
        var table = tableMapper.toTable(request);
        return tableMapper.toTableResponse(tableRepository.save(table));
    }

    @Transactional(readOnly = true)
    public PageResponse<TableResponse> getAll(int page, int size, String search, String status, String type, String area) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Specification<Table> spec = Specification.where(TableSpecification.hasSearchText(search))
                .and(TableSpecification.hasStatus(status))
                .and(TableSpecification.hasType(type))
                .and(TableSpecification.hasArea(area));
        Page<Table> tablePage = tableRepository.findAll(spec, pageable);
        List<TableResponse> responses = tablePage.getContent()
                .stream()
                .map(tableMapper::toTableResponse)
                .toList();
        return PageResponse.of(tablePage, responses);
    }

    public TableResponse update(String id, TableUpdateRequest request) {
        Table table = tableRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_NOT_FOUND));
        tableMapper.updateTable(request, table);
        return tableMapper.toTableResponse(tableRepository.saveAndFlush(table));
    }

    public void delete(String id) {
        Table table = tableRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_NOT_FOUND));
        if (table.getStatus() == TableStatus.DELETED)
            throw new AppException(ErrorCode.TABLE_ALREADY_DELETED);
        table.setStatus(TableStatus.DELETED);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentModifier = (authentication != null &&
                authentication.isAuthenticated() &&
                !(authentication instanceof AnonymousAuthenticationToken))
                ? authentication.getName()
                : "ANONYMOUS";
        table.setDeletedBy(currentModifier);
        table.setDeletedAt(Instant.now());
        tableRepository.saveAndFlush(table);
    }

    public void restore(String id) {
        Table table = tableRepository.findByIdIncludeDeleted(id)
                .orElseThrow(() -> new AppException(ErrorCode.TABLE_NOT_FOUND));
        if (table.getDeletedAt() == null) {
            throw new AppException(ErrorCode.TABLE_NOT_DELETED);
        }
        table.setDeletedAt(null);
        table.setDeletedBy(null);
        table.setStatus(TableStatus.MAINTENANCE);
        tableRepository.saveAndFlush(table);
    }

    @Transactional(readOnly = true)
    public PageResponse<TableResponse> getTrash(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Table> trashPage = tableRepository.findTrashWithFilter(search, pageable);
        List<TableResponse> responses = trashPage.getContent()
                .stream()
                .map(tableMapper::toTableResponse)
                .toList();
        return PageResponse.of(trashPage, responses);
    }
}
