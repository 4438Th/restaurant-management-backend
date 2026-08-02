package com.hth4438.restaurant_management_backend.modules.identity.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.UserStatus;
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
public class UserUpdateRequest {
    @Size(min = 6, message = "PASSWORD_SIZE_INVALID")
    String password;
    @NotBlank(message = "FIELD_REQUIRED")
    String fullName;
    @NotBlank(message = "FIELD_REQUIRED")
    @Pattern(regexp = "^[0-9]{10}$", message = "PHONE_FORMAT_INVALID")
    String phoneNumber;
    @NotBlank(message = "FIELD_REQUIRED")
    @Email(message = "EMAIL_FORMAT_INVALID")
    String email;
    @NotNull(message = "FIELD_REQUIRED")
    @Past(message = "DOB_PAST_INVALID")
    LocalDate dob;
    @NotNull(message = "FIELD_REQUIRED")
    UserStatus status;
    @NotEmpty(message = "ROLES_LIST_EMPTY")
    Set<String> roles;
}
