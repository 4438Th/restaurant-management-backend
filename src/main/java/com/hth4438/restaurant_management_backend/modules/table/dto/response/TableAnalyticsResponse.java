package com.hth4438.restaurant_management_backend.modules.table.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.TableArea;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableAnalyticsResponse {
    long totalTables;
    Map<TableStatus, Long> totalByStatus;
    Map<TableType, Long> totalByType;
    Map<TableArea, Long> totalByArea;
}
