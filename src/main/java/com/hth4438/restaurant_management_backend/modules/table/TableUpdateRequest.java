package com.hth4438.restaurant_management_backend.modules.table;

import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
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
public class TableUpdateRequest {
    String tableName;

    @Min(value = 1, message = "Sức chứa tối thiểu là 1")
    Integer capacity;

    TableStatus status;

    TableType type;

    String area;
}
