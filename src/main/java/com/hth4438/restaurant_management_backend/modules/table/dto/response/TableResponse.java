package com.hth4438.restaurant_management_backend.modules.table.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.TableArea;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableResponse {
    String id;
    String tableName;
    Integer capacity;
    TableType type;
    TableStatus status;
    TableArea area;
    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;
    Instant deletedAt;
    String deletedBy;
}
