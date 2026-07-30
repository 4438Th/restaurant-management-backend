package com.hth4438.restaurant_management_backend.common.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CursorPageRequest {
    String lastId;
    Instant lastCreatedAt;
    int size = 10;
    String direction = "DESC";
}
