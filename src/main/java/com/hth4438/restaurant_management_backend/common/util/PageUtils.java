package com.hth4438.restaurant_management_backend.common.util;

import com.hth4438.restaurant_management_backend.common.dto.CursorPageResponse;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageResponse;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import lombok.experimental.UtilityClass;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@UtilityClass
public class PageUtils {

    @Transactional(readOnly = true)
    public <E, DTO> OffsetPageResponse<DTO> toOffsetPage(
            JpaSpecificationExecutor<E> specExecutor,
            Specification<E> spec,
            Pageable pageable,
            Function<E, DTO> mapper) {

        Page<E> page = specExecutor.findAll(spec, pageable);
        List<DTO> dtoList = page.getContent().stream().map(mapper).toList();

        return OffsetPageResponse.of(page, dtoList);
    }

    @Transactional(readOnly = true)
    public <E extends AuditEntity, DTO> CursorPageResponse<DTO> toCursorPage(
            JpaSpecificationExecutor<E> specExecutor,
            Specification<E> spec,
            String idFieldName,
            Function<E, String> idExtractor,
            String cursorToken,
            int pageSize,
            String direction,
            Function<E, DTO> mapper) {

        boolean isDesc = "DESC".equalsIgnoreCase(direction);
        final String sortField = "createdAt";

        String lastId = null;
        Instant lastCreatedAt = null;
        if (StringUtils.hasText(cursorToken)) {
            try {
                String decoded = new String(Base64.getDecoder().decode(cursorToken), StandardCharsets.UTF_8);
                String[] parts = decoded.split(",");
                if (parts.length == 2) {
                    lastId = parts[0];
                    lastCreatedAt = Instant.parse(parts[1]);
                }
            } catch (Exception ignored) {
                // Ignore malformed cursor tokens
            }
        }

        final String finalLastId = lastId;
        final Instant finalLastCreatedAt = lastCreatedAt;

        Specification<E> cursorSpec = (root, query, cb) -> {
            Predicate filterPredicate = cb.conjunction();
            if (spec != null) {
                Predicate p = spec.toPredicate(root, query, cb);
                if (p != null) {
                    filterPredicate = p;
                }
            }

            Path<?> idPath = root.get(idFieldName);
            Object parsedId = finalLastId;
            if (StringUtils.hasText(finalLastId) && UUID.class.isAssignableFrom(idPath.getJavaType())) {
                parsedId = UUID.fromString(finalLastId);
            }

            if (StringUtils.hasText(finalLastId) && finalLastCreatedAt != null) {
                Path<Instant> createdAtPath = root.get(sortField);

                Predicate primaryPredicate;
                Predicate equalCreatedAt = cb.equal(createdAtPath, finalLastCreatedAt);
                Predicate secondaryIdPredicate;

                if (isDesc) {
                    primaryPredicate = cb.lessThan(createdAtPath, finalLastCreatedAt);
                    secondaryIdPredicate = buildComparePredicate(cb, idPath, parsedId, true);
                } else {
                    primaryPredicate = cb.greaterThan(createdAtPath, finalLastCreatedAt);
                    secondaryIdPredicate = buildComparePredicate(cb, idPath, parsedId, false);
                }

                Predicate cursorPredicate = cb.or(
                        primaryPredicate,
                        cb.and(equalCreatedAt, secondaryIdPredicate)
                );

                return cb.and(filterPredicate, cursorPredicate);
            }

            return filterPredicate;
        };

        Sort sort = isDesc
                ? Sort.by(Sort.Direction.DESC, sortField, idFieldName)
                : Sort.by(Sort.Direction.ASC, sortField, idFieldName);

        List<E> entities = specExecutor.findAll(cursorSpec, PageRequest.of(0, pageSize + 1, sort)).getContent();

        boolean hasNext = entities.size() > pageSize;
        List<E> resultList = hasNext ? entities.subList(0, pageSize) : entities;

        String nextCursorToken = null;
        if (!resultList.isEmpty() && hasNext) {
            E lastEntity = resultList.getLast();
            String rawCursor = idExtractor.apply(lastEntity) + "," + lastEntity.getCreatedAt().toString();
            nextCursorToken = Base64.getEncoder().encodeToString(rawCursor.getBytes(StandardCharsets.UTF_8));
        }

        return CursorPageResponse.<DTO>builder()
                .data(resultList.stream().map(mapper).toList())
                .nextCursor(nextCursorToken)
                .hasNext(hasNext)
                .build();
    }

    /**
     * Helper safe generic casting for Comparable expressions in JPA Criteria
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Predicate buildComparePredicate(CriteriaBuilder cb, Path<?> path, Object value, boolean isLessThan) {
        if (isLessThan) {
            return cb.lessThan((Path<Comparable>) path, (Comparable) value);
        }
        return cb.greaterThan((Path<Comparable>) path, (Comparable) value);
    }

    public static Pageable mapSortToNative(Pageable pageable) {
        if (pageable.getSort().isUnsorted()) {
            return pageable;
        }

        Sort mappedSort = Sort.by(
                pageable.getSort().stream()
                        .map(order -> new Sort.Order(
                                order.getDirection(),
                                order.getProperty().replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase()
                        ))
                        .toList()
        );

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), mappedSort);
    }
}