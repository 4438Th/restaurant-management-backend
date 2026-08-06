package com.hth4438.restaurant_management_backend.modules.order.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderCreateRequest {

    @NotBlank(message = "FIELD_REQUIRED")
    String tableId;

    String reservationId;

    @Size(min = 2, max = 50, message = "USERNAME_SIZE_INVALID")
    String customerName;

    @Pattern(regexp = "^[0-9]{10}$", message = "PHONE_FORMAT_INVALID")
    String customerPhone;

    List<OrderItemCreateRequest> items;
}