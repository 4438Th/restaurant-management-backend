package com.hth4438.restaurant_management_backend.common.base;

import com.hth4438.restaurant_management_backend.common.dto.CursorPageResponse;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;

public abstract class BaseServiceImpl<E, DTO, ID> implements BaseService<E, DTO, ID> {

    protected abstract JpaRepository<E, ID> getRepository();

    protected abstract JpaSpecificationExecutor<E> getSpecExecutor();

    protected abstract DTO toDto(E entity);

    protected abstract String getIdFieldName();

    protected abstract String rootIdExtractor(E entity);

    @Override
    @Transactional
    public void delete(ID id) {
        E entity = getRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Entity not found with id: " + id));

        if (entity instanceof SoftDeletable softDeletable) {
            softDeletable.applySoftDeleteState();
            getRepository().save(entity);
        } else {
            getRepository().delete(entity);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OffsetPageResponse<DTO> getOffsetPage(Specification<E> spec, Pageable pageable) {
        Page<E> page = getSpecExecutor().findAll(spec, pageable);
        List<DTO> dtoList = page.getContent().stream().map(this::toDto).toList();
        return OffsetPageResponse.of(page, dtoList);
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPageResponse<DTO> getCursorPage(
            String lastId,
            Instant lastCreatedAt, // Giá trị createdAt của bản ghi cuối cùng trang trước
            int pageSize,
            String direction,
            Specification<E> spec) {

        boolean isCcDesc = "DESC".equalsIgnoreCase(direction);
        final String sortField = "createdAt"; // Tận dụng trường có sẵn từ AuditEntity
        final String idField = getIdFieldName();

        Specification<E> cursorSpec = (root, query, cb) -> {
            Predicate filterPredicate = spec != null ? spec.toPredicate(root, query, cb) : null;
            if (filterPredicate == null) filterPredicate = cb.conjunction();

            // 1. Thiết lập Cấu hình Sắp xếp (Multi-column Order)
            if (isCcDesc) {
                query.orderBy(cb.desc(root.get(sortField)), cb.desc(root.get(idField)));
            } else {
                query.orderBy(cb.asc(root.get(sortField)), cb.asc(root.get(idField)));
            }

            // 2. Xử lý điều kiện Cursor nếu có trang trước
            if (StringUtils.hasText(lastId) && lastCreatedAt != null) {
                Predicate cursorPredicate;

                if (isCcDesc) {
                    // Biểu thức: (createdAt < lastValue) OR (createdAt == lastValue AND id < lastId)
                    Predicate lessThanValue = cb.lessThan(root.get(sortField), lastCreatedAt);
                    Predicate equalValue = cb.equal(root.get(sortField), lastCreatedAt);
                    Predicate lessThanId = cb.lessThan(root.get(idField), lastId);

                    cursorPredicate = cb.or(lessThanValue, cb.and(equalValue, lessThanId));
                } else {
                    // Biểu thức: (createdAt > lastValue) OR (createdAt == lastValue AND id > lastId)
                    Predicate greaterThanValue = cb.greaterThan(root.get(sortField), lastCreatedAt);
                    Predicate equalValue = cb.equal(root.get(sortField), lastCreatedAt);
                    Predicate greaterThanId = cb.greaterThan(root.get(idField), lastId);

                    cursorPredicate = cb.or(greaterThanValue, cb.and(equalValue, greaterThanId));
                }
                return cb.and(filterPredicate, cursorPredicate);
            }

            return filterPredicate;
        };

        // Truy vấn thừa ra 1 bản ghi để check xem có trang tiếp theo (hasNext) không
        Pageable limitPageable = PageRequest.of(0, pageSize + 1);
        List<E> entities = getSpecExecutor().findAll(cursorSpec, limitPageable).getContent();

        boolean hasNext = entities.size() > pageSize;
        List<E> resultList = hasNext ? entities.subList(0, pageSize) : entities;

        List<DTO> dtoList = resultList.stream().map(this::toDto).toList();

        // Tạo con trỏ cho trang kế tiếp
        String nextCursorId = null;
        Instant nextCursorValue = null;

        if (!resultList.isEmpty()) {
            E lastEntity = resultList.getLast();
            nextCursorId = String.valueOf(rootIdExtractor(lastEntity));
            // Lấy trường đại diện createdAt (giả định bạn có hàm getter hoặc phản chiếu từ AuditEntity)
            nextCursorValue = ((AuditEntity) lastEntity).getCreatedAt();
        }

        return CursorPageResponse.<DTO>builder()
                .data(dtoList)
                .nextCursor(nextCursorId) // Bạn có thể đóng gói chuỗi này bao gồm cả Id lẫn Value bằng Base64 nếu muốn giấu Client
                .hasNext(hasNext)
                .build();
    }
}