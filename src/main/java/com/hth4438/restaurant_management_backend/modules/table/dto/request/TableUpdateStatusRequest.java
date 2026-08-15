package com.hth4438.restaurant_management_backend.modules.table.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableUpdateStatusRequest {
    TableStatus status;
}
