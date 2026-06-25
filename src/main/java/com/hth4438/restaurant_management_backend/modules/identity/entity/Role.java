package com.hth4438.restaurant_management_backend.modules.identity.entity;

import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Role extends AuditEntity {
    @Id
    @EqualsAndHashCode.Include
    String name;
    String description;
    @ManyToMany
    @Builder.Default
    Set<Permission> permissions = new HashSet<>();
}
