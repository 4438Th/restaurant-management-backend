package com.hth4438.restaurant_management_backend.modules.menu.entity;

import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import com.hth4438.restaurant_management_backend.common.constant.business.MenuCategoryStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@SQLRestriction("deleted_at IS NULL")
public class MenuCategory extends AuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    @Column(unique = true, nullable = false)
    @EqualsAndHashCode.Include
    String categoryName;
    String description;
    @Builder.Default
    @Enumerated(EnumType.STRING)
    MenuCategoryStatus status = MenuCategoryStatus.DRAFT;
}
