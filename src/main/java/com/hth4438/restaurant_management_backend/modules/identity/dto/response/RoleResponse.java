package com.hth4438.restaurant_management_backend.modules.identity.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleResponse {
    String name;
    String description;
    Set<String> permissions;

    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;
}
