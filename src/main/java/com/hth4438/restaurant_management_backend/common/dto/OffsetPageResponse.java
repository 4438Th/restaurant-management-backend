package com.hth4438.restaurant_management_backend.common.dto;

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
    List<T> data;

    public static <T, E> OffsetPageResponse<T> of(Page<E> pageNode, List<T> dtoList) {
        return OffsetPageResponse.<T>builder()
                .currentPage(pageNode.getNumber() + 1)
                .totalPages(pageNode.getTotalPages())
                .pageSize(pageNode.getSize())
                .totalElements(pageNode.getTotalElements())
                .data(dtoList)
                .build();
    }
}
