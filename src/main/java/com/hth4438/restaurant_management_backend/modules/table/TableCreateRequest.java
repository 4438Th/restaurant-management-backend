package com.hth4438.restaurant_management_backend.modules.table;

import com.hth4438.restaurant_management_backend.common.constant.business.TableType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableCreateRequest {
    @NotBlank(message = "FIELD_REQUIRED")
    String tableName;
    @NotNull(message = "FIELD_REQUIRED")
    @Min(value = 1, message = "Sức chứa tối thiểu là 1")
    Integer capacity;
    @NotNull(message = "FIELD_REQUIRED")
    TableType type;
    @NotBlank(message = "FIELD_REQUIRED")
    String area;
}
