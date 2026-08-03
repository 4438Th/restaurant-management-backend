package com.hth4438.restaurant_management_backend.common.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PageResponse<T> {
    int currentPage;
    int totalPages;
    int pageSize;
    long totalElements;
    String nextPageUrl;
    String previousPageUrl;
    List<T> data;

    public static <T, E> PageResponse<T> of(Page<E> pageNode, List<T> dtoList) {
        int current = pageNode.getNumber() + 1;
        int size = pageNode.getSize();

        String nextUrl = pageNode.hasNext() ?
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .replaceQueryParam("page", current + 1)
                        .replaceQueryParam("size", size)
                        .toUriString() : null;

        String prevUrl = pageNode.hasPrevious() ?
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .replaceQueryParam("page", current - 1)
                        .replaceQueryParam("size", size)
                        .toUriString() : null;

        return PageResponse.<T>builder()
                .currentPage(current)
                .totalPages(pageNode.getTotalPages())
                .pageSize(size)
                .totalElements(pageNode.getTotalElements())
                .nextPageUrl(nextUrl)
                .previousPageUrl(prevUrl)
                .data(dtoList)
                .build();
    }
}
