package com.hth4438.restaurant_management_backend.modules.menu.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MenuCategoryCreateRequest {
    @NotBlank(message = "FIELD_REQUIRED")
    @Size(max = 100, message = "Category name cannot exceed 100 characters")
    String categoryName;
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    String description;
}
