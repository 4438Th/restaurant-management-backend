package com.hth4438.restaurant_management_backend.modules.order.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SendItemsToPreparationRequest {
    @NotEmpty(message = "ORDER_ITEMS_LIST_EMPTY")
    List<@NotBlank(message = "ORDER_ITEM_ID_REQUIRED") String> itemIds;
}