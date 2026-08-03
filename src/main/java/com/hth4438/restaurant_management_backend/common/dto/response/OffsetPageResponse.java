package com.hth4438.restaurant_management_backend.common.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OffsetPageResponse<T> {
    int currentPage;
    int totalPages;
    int pageSize;
    long totalElements;
    Boolean hasNext;
    Boolean hasPrevious;
    Integer nextPage;
    Integer previousPage;

    List<T> data;

    public static <T, E> OffsetPageResponse<T> of(Page<E> pageNode, List<T> dtoList) {
        int currentPage = pageNode.getNumber() + 1;

        return OffsetPageResponse.<T>builder()
                .currentPage(currentPage)
                .totalPages(pageNode.getTotalPages())
                .pageSize(pageNode.getSize())
                .totalElements(pageNode.getTotalElements())
                .hasNext(pageNode.hasNext())
                .hasPrevious(pageNode.hasPrevious())
                .nextPage(pageNode.hasNext() ? currentPage + 1 : null)
                .previousPage(pageNode.hasPrevious() ? currentPage - 1 : null)
                .data(dtoList)
                .build();
    }
}
