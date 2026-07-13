package com.hth4438.restaurant_management_backend.modules.table.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.TableArea;
import com.hth4438.restaurant_management_backend.common.constant.business.TableType;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableCreateRequest {
    @NotBlank(message = "FIELD_REQUIRED")
    @Size(min = 2, max = 50, message = "TABLE_NAME_INVALID_SIZE")
    String tableName;
    @NotNull(message = "FIELD_REQUIRED")
    @Min(value = 1, message = "TABLE_CAPACITY_NEGATIVE")
    @Max(value = 50, message = "TABLE_CAPACITY_TOO_HIGH")
    Integer capacity;
    @NotNull(message = "FIELD_REQUIRED")
    TableType type;
    @NotNull(message = "FIELD_REQUIRED")
    TableArea area;
}
