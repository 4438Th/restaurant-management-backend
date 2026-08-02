package com.hth4438.restaurant_management_backend.common.contract;

import java.time.Instant;

public interface Auditable {
    Instant getCreatedAt();
    void setCreatedAt(Instant createdAt);

    Instant getUpdatedAt();
    void setUpdatedAt(Instant updatedAt);

}
