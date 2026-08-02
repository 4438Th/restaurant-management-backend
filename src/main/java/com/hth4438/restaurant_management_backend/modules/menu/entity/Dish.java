package com.hth4438.restaurant_management_backend.modules.menu.entity;

import com.hth4438.restaurant_management_backend.common.constant.business.DishStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.DishType;
import com.hth4438.restaurant_management_backend.common.contract.SoftDeletable;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

@Entity
@Table(name = "dishes")
@SQLDelete(sql = "UPDATE dishes SET deleted_at = NOW(), status = 'DELETED' WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Dish extends AuditEntity implements SoftDeletable {

    @Id
    @Builder.Default
    @EqualsAndHashCode.Include
    String id = java.util.UUID.randomUUID().toString();

    @Column(nullable = false, unique = true)
    String dishName;

    @Column(columnDefinition = "TEXT")
    String description;

    @Column(nullable = false, precision = 38, scale = 2)
    BigDecimal price;

    String imageUrl;

    @Column(nullable = false)
    String unit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    DishType type;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    DishStatus status = DishStatus.ARCHIVED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    MenuCategory category;

    @Override
    public boolean isDeleted() {
        return getDeletedAt() != null || getStatus() == DishStatus.DELETED;
    }

    @Override
    public void softDelete() {
        setStatus(DishStatus.DELETED);
    }

    @Override
    public void restore() {
        this.setDeletedAt(null);
        this.setDeletedBy(null);
        this.setStatus(DishStatus.ARCHIVED);
    }
}