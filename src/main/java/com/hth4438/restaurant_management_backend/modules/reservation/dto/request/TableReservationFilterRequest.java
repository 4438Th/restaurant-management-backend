package com.hth4438.restaurant_management_backend.modules.reservation.dto.request;

import com.hth4438.restaurant_management_backend.common.dto.CursorPageRequest;
import com.hth4438.restaurant_management_backend.common.dto.OffsetPageRequest;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

@Data
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableReservationFilterRequest extends CursorPageRequest {
    String search;
    String status;
}
