package com.hth4438.restaurant_management_backend.modules.order.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderChangeTableRequest {

    @NotBlank(message = "FIELD_REQUIRED")
    String newTableId;
}
