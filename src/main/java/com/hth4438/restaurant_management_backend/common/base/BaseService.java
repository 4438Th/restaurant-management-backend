package com.hth4438.restaurant_management_backend.common.base;

import com.hth4438.restaurant_management_backend.common.dto.CursorPageResponse;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

public interface BaseService<E, DTO, ID> {
   
    void delete(ID id);

    OffsetPageResponse<DTO> getOffsetPage(Specification<E> spec, Pageable pageable);

    CursorPageResponse<DTO> getCursorPage(String lastId, int pageSize, Specification<E> spec);
}
