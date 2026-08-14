package com.hth4438.restaurant_management_backend.modules.reservation.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PreOrderItemRequest {
    @NotBlank(message = "FIELD_REQUIRED")
    String dishId;

    @NotNull(message = "FIELD_REQUIRED")
    @Min(value = 1, message = "QUANTITY_INVALID")
    Integer quantity;

    @Size(max = 255, message = "NOTE_SIZE_INVALID")
    String note;
}