package com.hth4438.restaurant_management_backend.common.dto.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OffsetPageRequest {
    int page = 1;
    int size = 10;
    String sortBy = "createdAt";
    String direction = "desc";
}
