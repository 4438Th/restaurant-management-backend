package com.hth4438.restaurant_management_backend.modules.menu.entity;

import com.hth4438.restaurant_management_backend.common.base.SoftDeletable;
import com.hth4438.restaurant_management_backend.common.constant.business.MenuCategoryStatus;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "menu_categories")
@FilterDef(name = "excludeDeletedMenuCategoryFilter")
@Filter(name = "excludeDeletedMenuCategoryFilter", condition = "deleted_at IS NULL")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class MenuCategory extends AuditEntity implements SoftDeletable {
    @Id
    @Builder.Default
    @EqualsAndHashCode.Include
    String id = java.util.UUID.randomUUID().toString();

    @Column(unique = true, nullable = false)
    String categoryName;

    @Column(columnDefinition = "TEXT")
    String description;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    MenuCategoryStatus status = MenuCategoryStatus.DRAFT;

    @Builder.Default
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    List<Dish> dishes = new ArrayList<>();

    @Override
    public boolean isDeletedEntity() {
        return this.status == MenuCategoryStatus.DELETED;
    }

    @Override
    public void applySoftDeleteState() {
        this.status = MenuCategoryStatus.DELETED;
    }

    @Override
    public void restoreEntityState() {
        this.status = MenuCategoryStatus.DRAFT;
    }
}