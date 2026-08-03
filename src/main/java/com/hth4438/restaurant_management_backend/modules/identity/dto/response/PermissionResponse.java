package com.hth4438.restaurant_management_backend.modules.identity.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PermissionResponse {
    String name;
    String description;

    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;
}
