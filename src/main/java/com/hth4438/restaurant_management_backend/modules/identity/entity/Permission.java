package com.hth4438.restaurant_management_backend.modules.identity.entity;

import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Permission extends AuditEntity {
    @Id
    @EqualsAndHashCode.Include
    @Column(length = 50)
    String name;

    @Column(length = 255)
    String description;
}
