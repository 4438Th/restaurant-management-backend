package com.hth4438.restaurant_management_backend.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserCreateRequest {
    @NotBlank(message = "FIELD_REQUIRED")
    @Size(min = 3, max = 50, message = "USERNAME_INVALID_SIZE")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "USERNAME_INVALID_PATTERN")
    String username;
    @NotBlank(message = "FIELD_REQUIRED")
    @Size(min = 6, message = "PASSWORD_INVALID_SIZE")
    String password;
    @NotBlank(message = "FIELD_REQUIRED")
    String fullName;
    @Pattern(regexp = "^[0-9]{10}$", message = "PHONE_INVALID_FORMAT")
    String phoneNumber;
    @NotBlank(message = "FIELD_REQUIRED")
    @Email(message = "EMAIL_INVALID_FORMAT")
    String email;
    @NotNull(message = "FIELD_REQUIRED")
    @Past(message = "DOB_INVALID_PAST")
    @JsonFormat(pattern = "d/M/yyyy")
    LocalDate dob;
    @NotEmpty(message = "ROLES_CANNOT_BE_EMPTY")
    Set<String> roles;
}
