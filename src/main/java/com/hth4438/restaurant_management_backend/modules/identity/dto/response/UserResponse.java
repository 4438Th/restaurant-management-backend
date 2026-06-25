package com.hth4438.restaurant_management_backend.modules.identity.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    String id;

    String username;
    String fullName;
    String status;
    String email;
    String phoneNumber;
    LocalDate dob;

    Set<String> roles;
    Set<String> permissions;

    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;

    Instant deletedAt;
    String deletedBy;
}
