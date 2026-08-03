package com.hth4438.restaurant_management_backend.modules.identity.dto.request;

import com.hth4438.restaurant_management_backend.common.dto.request.OffsetPageRequest;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

@Data
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserFilterRequest extends OffsetPageRequest {
    String search;
    String status;
    String role;
}
