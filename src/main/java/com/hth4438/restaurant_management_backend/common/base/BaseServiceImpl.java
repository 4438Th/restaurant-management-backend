package com.hth4438.restaurant_management_backend.common.base;

import com.hth4438.restaurant_management_backend.common.dto.CursorPageResponse;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageResponse;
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
    public CursorPageResponse<DTO> getCursorPage(String lastId, int pageSize, Specification<E> spec) {
        final String idField = getIdFieldName();

        Specification<E> cursorSpec = (root, query, cb) -> {
            Predicate filterPredicate = spec != null ? spec.toPredicate(root, query, cb) : null;
            if (filterPredicate == null) filterPredicate = cb.conjunction();

            query.orderBy(cb.asc(root.get(idField)));

            if (StringUtils.hasText(lastId)) {
                Predicate cursorPredicate = cb.greaterThan(root.get(idField), lastId);
                return cb.and(filterPredicate, cursorPredicate);
            }
            return filterPredicate;
        };

        Pageable limitPageable = PageRequest.of(0, pageSize + 1);
        List<E> entities = getSpecExecutor().findAll(cursorSpec, limitPageable).getContent();

        boolean hasNext = entities.size() > pageSize;
        List<E> resultList = hasNext ? entities.subList(0, pageSize) : entities;

        List<DTO> dtoList = resultList.stream().map(this::toDto).toList();
        String nextCursor = resultList.isEmpty() ? null : String.valueOf(rootIdExtractor(resultList.getLast()));

        return CursorPageResponse.<DTO>builder()
                .data(dtoList)
                .nextCursor(nextCursor)
                .hasNext(hasNext)
                .build();
    }
}