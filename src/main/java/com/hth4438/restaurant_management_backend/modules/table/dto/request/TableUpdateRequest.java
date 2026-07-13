package com.hth4438.restaurant_management_backend.modules.table.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.TableArea;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TableType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableUpdateRequest {
    @Size(min = 2, max = 50, message = "TABLE_NAME_INVALID_SIZE")
    String tableName;
    @Min(value = 1, message = "TABLE_CAPACITY_NEGATIVE")
    @Max(value = 50, message = "TABLE_CAPACITY_TOO_HIGH")
    Integer capacity;
    TableStatus status;
    TableType type;
    TableArea area;
}
